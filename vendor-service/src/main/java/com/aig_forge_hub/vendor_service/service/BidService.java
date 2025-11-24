package com.aig_forge_hub.vendor_service.service; // Use your package name

import com.aig_forge_hub.vendor_service.dto.AdminBidDto;
import com.aig_forge_hub.vendor_service.dto.BidRequestDto;
import com.aig_forge_hub.vendor_service.dto.BidResponseDto;
import com.aig_forge_hub.vendor_service.dto.PublicBidDto; // <-- NEW IMPORT
import com.aig_forge_hub.vendor_service.model.Bid;
import com.aig_forge_hub.vendor_service.model.Rfq;
import com.aig_forge_hub.vendor_service.repository.BidRepository;
import com.aig_forge_hub.vendor_service.repository.RfqRepository;
import com.aig_forge_hub.vendor_service.repository.RfqVendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BidService {

    private final BidRepository bidRepository;
    private final RfqRepository rfqRepository;
    private final RfqVendorRepository rfqVendorRepository;

    @Transactional
    public BidResponseDto submitBid(BidRequestDto request, Long vendorId) {

        // 1. Find RFQ
        Rfq rfq = rfqRepository.findById(request.getRfqId())
                .orElseThrow(() -> new RuntimeException("RFQ not found"));

        // 2. SECURITY: Is invited?
        boolean isInvited = rfq.getAssignedVendors().stream()
                .anyMatch(av -> av.getVendorId().equals(vendorId));

        if (!isInvited) {
            throw new RuntimeException("Access Denied: You are not invited.");
        }

        // 3. DATE CHECK
        if (rfq.getBidExpiryDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Bidding closed: This RFQ has expired.");
        }

        // --- CHANGE: WE REMOVED THE "DUPLICATE CHECK" ---
        // Vendors can now bid as many times as they want!

        // 4. Create Bid
        Bid bid = Bid.builder()
                .rfq(rfq)
                .vendorId(vendorId)
                .bidAmount(request.getBidAmount())
                .expectedDeliveryDate(request.getExpectedDeliveryDate())
                .notes(request.getNotes())
                .status("PENDING")
                .build();

        Bid savedBid = bidRepository.save(bid);

        return BidResponseDto.builder()
                .bidId(savedBid.getId())
                .rfqNumber(rfq.getRfqNumber())
                .bidAmount(savedBid.getBidAmount())
                .status(savedBid.getStatus())
                .submittedAt(savedBid.getSubmittedAt())
                .build();
    }

    // --- NEW METHOD: Get Ranked Bids ---
    public List<PublicBidDto> getRankedBids(Long rfqId, Long currentVendorId) {
        List<Bid> allBids = bidRepository.findByRfqIdOrderByBidAmountAsc(rfqId);

        return allBids.stream().map(bid -> {
            boolean isMine = bid.getVendorId().equals(currentVendorId);

            return PublicBidDto.builder()
                    .bidAmount(bid.getBidAmount())
                    .submittedAt(bid.getSubmittedAt())
                    .isMine(isMine) // True if this is MY bid
                    .vendorName(isMine ? "You" : "Competitor") // Hide competitor names
                    .build();
        }).collect(Collectors.toList());
    }

    public List<AdminBidDto> getBidsForAdmin(Long rfqId) {
        List<Bid> bids = bidRepository.findByRfqIdOrderByBidAmountAsc(rfqId);
        return bids.stream().map(bid -> AdminBidDto.builder()
                .id(bid.getId())
                .vendorId(bid.getVendorId())
                .bidAmount(bid.getBidAmount())
                .expectedDeliveryDate(bid.getExpectedDeliveryDate())
                .notes(bid.getNotes())
                .status(bid.getStatus())
                .submittedAt(bid.getSubmittedAt())
                .build()
        ).collect(Collectors.toList());
    }

    @Transactional
    public void awardBid(Long rfqId, Long winningBidId) {
        // Fetch all bids for this RFQ
        List<Bid> bids = bidRepository.findByRfqIdOrderByBidAmountAsc(rfqId);

        for (Bid bid : bids) {
            if (bid.getId().equals(winningBidId)) {
                bid.setStatus("ACCEPTED");
            } else {
                bid.setStatus("REJECTED");
            }
            bidRepository.save(bid);
        }
    }

}