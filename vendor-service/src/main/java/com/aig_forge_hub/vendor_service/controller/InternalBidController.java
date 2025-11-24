package com.aig_forge_hub.vendor_service.controller; // Use your package name

import com.aig_forge_hub.vendor_service.dto.AdminBidDto;
import com.aig_forge_hub.vendor_service.service.BidService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vendor/internal/bids") // Internal prefix
@RequiredArgsConstructor
public class InternalBidController {

    private final BidService bidService;

    @GetMapping("/rfq/{rfqId}")
    public ResponseEntity<List<AdminBidDto>> getBidsForRfq(@PathVariable Long rfqId) {
        return ResponseEntity.ok(bidService.getBidsForAdmin(rfqId));
    }

    @PutMapping("/rfq/{rfqId}/award/{bidId}")
    public ResponseEntity<Void> awardBid(
            @PathVariable Long rfqId,
            @PathVariable Long bidId
    ) {
        bidService.awardBid(rfqId, bidId);
        return ResponseEntity.ok().build();
    }
}