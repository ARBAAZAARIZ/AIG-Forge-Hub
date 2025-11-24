package com.aig_forge_hub.vendor_service.repository;

import com.aig_forge_hub.vendor_service.model.Bid;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    // "Find all bids made by THIS vendor"
    List<Bid> findByVendorId(Long vendorId);

    // "Has this vendor already bid on this RFQ?" (To prevent double bidding)
    boolean existsByRfqIdAndVendorId(Long rfqId, Long vendorId);

    List<Bid> findByRfqIdOrderByBidAmountAsc(Long rfqId);
}