package com.aig_forge_hub.admin_service.service; // Use your package name

import com.aig_forge_hub.admin_service.client.VendorServiceClient;
import com.aig_forge_hub.admin_service.dto.RfqCreateRequestDto;
import com.aig_forge_hub.admin_service.dto.RfqLineItemDto;
import com.aig_forge_hub.admin_service.dto.RfqListResponseDto;
import com.aig_forge_hub.admin_service.dto.VendorBidDto;
import com.aig_forge_hub.admin_service.model.Rfq;
import com.aig_forge_hub.admin_service.model.RfqLineItem;
import com.aig_forge_hub.admin_service.model.RfqVendor;
import com.aig_forge_hub.admin_service.repository.RfqRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong; // We'll use this for a simple RFQ number
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RfqService {

    // We only need the *main* RFQ repository.
    // Why? Because of the "CascadeType.ALL" we set up on the Rfq entity.
    // When we save the "parent" (Rfq), Hibernate will
    // automatically save all the "children" (LineItems and Vendors) for us.

    private final RfqRepository rfqRepository;

    // A simple, temporary way to generate unique RFQ numbers
    private final AtomicLong rfqCounter = new AtomicLong(0);

    private final VendorServiceClient vendorServiceClient;

    /**
     * This is the "brain" for your flow.
     * It's "@Transactional", so if any step fails,
     * the entire operation is "rolled back."
     */
    @Transactional
    public Rfq createRfq(RfqCreateRequestDto requestDto, Long adminId) {

        // --- 1. Build the "Header" (the parent Rfq object) ---
        Rfq rfq = Rfq.builder()
                .rfqNumber(generateRfqNumber())
                .description(requestDto.getDescription())
                .deliveryLocation(requestDto.getDeliveryLocation())
                .requiredDeliveryDate(requestDto.getRequiredDeliveryDate())
                .factoryCode(requestDto.getFactoryCode())
                .bidStartDate(LocalDate.now()) //  current date
                .bidExpiryDate(requestDto.getBidExpiryDate())
                .contactMobile(requestDto.getContactMobile())
                .status("OPEN") // New RFQs are always "OPEN"
                .createdByAdminId(adminId)
                // Note: 'createdAt' is set automatically by @PrePersist
                .build();

        // --- 2. Build the "Product List" (the first child list) ---
        List<RfqLineItem> lineItems = new ArrayList<>();
        for (RfqLineItemDto itemDto : requestDto.getLineItems()) {
            RfqLineItem lineItem = RfqLineItem.builder()
                    .productName(itemDto.getProductName())
                    .requiredQuantity(itemDto.getRequiredQuantity())
                    .unitOfMeasurement(itemDto.getUnitOfMeasurement())
                    .rfq(rfq) // This is the CRITICAL link back to the parent
                    .build();
            lineItems.add(lineItem);
        }

        // --- 3. Build the "Assigned Vendor List" (the second child list) ---
        List<RfqVendor> assignedVendors = new ArrayList<>();
        for (Long vendorId : requestDto.getVendorIds()) {
            RfqVendor rfqVendor = RfqVendor.builder()
                    .vendorId(vendorId)
                    .notificationStatus("UNSEEN") // default to "UNSEEN"
                    .rfq(rfq) // This is the CRITICAL link back to the parent
                    .build();
            assignedVendors.add(rfqVendor);
        }

        // --- 4. "Attach" the lists to the parent RFQ ---
        rfq.setLineItems(lineItems);
        rfq.setAssignedVendors(assignedVendors);

        // --- 5. Save the "parent" RFQ ---
        // This is the "magic" part. Because of "Cascade.ALL",
        // this one line will save the RFQ *and* all its children
        // (the line items and the vendors) in one transaction.
        return rfqRepository.save(rfq);
    }

    // This is a simple helper to create a unique RFQ number
    private String generateRfqNumber() {
        // Generates a unique string like: "RFQ-2025-A1B2C3D4"
        String uniqueId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return String.format("RFQ-%d-%s", LocalDate.now().getYear(), uniqueId);
    }


    public List<RfqListResponseDto> getAllRfqs() {
        // 1. Fetch all RFQ entities (we'll sort by newest first)
        List<Rfq> rfqs = rfqRepository.findAll(); // You can add Sort.by("id").descending()

        // 2. Convert (map) the list of "heavy" Rfq objects
        //    to a list of "lightweight" DTOs using our helper method
        return rfqs.stream()
                .map(RfqListResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    // --- NEW: Get Bids for an RFQ ---
    public List<VendorBidDto> getBidsForRfq(Long rfqId) {
        // Just pass the call through to the Vendor Service
        return vendorServiceClient.getBidsForRfq(rfqId).getBody();
    }

    @Transactional
    public void awardRfq(Long rfqId, Long winningBidId) {
        // 1. Find the RFQ locally
        Rfq rfq = rfqRepository.findById(rfqId)
                .orElseThrow(() -> new RuntimeException("RFQ not found"));

        // 2. Update local status to "AWARDED" (and close it)
        rfq.setStatus("AWARDED");
        rfqRepository.save(rfq);

        // 3. Tell Vendor Service to mark the bids
        vendorServiceClient.awardBid(rfqId, winningBidId);
    }

}