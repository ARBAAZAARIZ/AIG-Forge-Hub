package com.aig_forge_hub.vendor_service.service; // Use your package name

import com.aig_forge_hub.vendor_service.dto.VendorRfqListItemDto;
import com.aig_forge_hub.vendor_service.model.Rfq;
import com.aig_forge_hub.vendor_service.model.RfqVendor;
import com.aig_forge_hub.vendor_service.repository.BidRepository;
import com.aig_forge_hub.vendor_service.repository.RfqRepository;
import com.aig_forge_hub.vendor_service.repository.RfqVendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VendorRfqService {

    private final RfqVendorRepository rfqVendorRepository;
    private final RfqRepository rfqRepository;
    private final BidRepository bidRepository;

    /**
     * Get the "Inbox" for a specific vendor.
     */
    public List<VendorRfqListItemDto> getVendorInbox(Long vendorId) {

        // 1. Find all assignments for this vendor
        List<RfqVendor> assignments = rfqVendorRepository.findByVendorId(vendorId);

        // 2. Map them to our DTO
        return assignments.stream().map(assignment -> {
            Rfq rfq = assignment.getRfq();

            // Check if this vendor has already placed a bid on this RFQ
            boolean hasBid = bidRepository.existsByRfqIdAndVendorId(rfq.getId(), vendorId);

            return VendorRfqListItemDto.builder()
                    .rfqId(rfq.getId())
                    .rfqNumber(rfq.getRfqNumber())
                    .description(rfq.getDescription())
                    .bidExpiryDate(rfq.getBidExpiryDate())
                    .status(rfq.getStatus())
                    .notificationStatus(assignment.getNotificationStatus()) // "UNSEEN" / "SEEN"
                    .hasBid(hasBid)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Get full details for one RFQ AND mark it as "SEEN".
     * This is called when the vendor clicks "View Details".
     */
    @Transactional
    public Rfq getRfqDetails(Long rfqId, Long vendorId) {

        // 1. Find the RFQ (throws error if not found)
        Rfq rfq = rfqRepository.findById(rfqId)
                .orElseThrow(() -> new RuntimeException("RFQ not found"));

        // 2. Find the "link" to this vendor so we can update the status
        //    (We stream filter here because the repo method returns a list,
        //     but there should only be one link per RFQ/Vendor pair).
        RfqVendor assignment = rfq.getAssignedVendors().stream()
                .filter(av -> av.getVendorId().equals(vendorId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("You are not assigned to this RFQ"));

        // 3. Mark as SEEN if it wasn't already
        if ("UNSEEN".equals(assignment.getNotificationStatus())) {
            assignment.setNotificationStatus("SEEN");
            rfqVendorRepository.save(assignment);
        }

        return rfq;
    }
}