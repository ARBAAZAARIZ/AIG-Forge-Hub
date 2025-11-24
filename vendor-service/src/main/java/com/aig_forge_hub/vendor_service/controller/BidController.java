package com.aig_forge_hub.vendor_service.controller; // Use your package name

import com.aig_forge_hub.vendor_service.dto.BidRequestDto;
import com.aig_forge_hub.vendor_service.dto.BidResponseDto;
import com.aig_forge_hub.vendor_service.dto.PublicBidDto;
import com.aig_forge_hub.vendor_service.service.BidService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendor/bids")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;

    /**
     * POST /api/vendor/bids/submit
     * Allows a vendor to place a bid.
     */
    @PostMapping("/submit")
    public ResponseEntity<BidResponseDto> submitBid(
            @RequestBody BidRequestDto request,
            @RequestHeader("X-User-Id") Long vendorId
    ) {
        return ResponseEntity.ok(bidService.submitBid(request, vendorId));
    }


    @GetMapping("/rfq/{rfqId}")
    public ResponseEntity<List<PublicBidDto>> getRankedBids(
            @PathVariable Long rfqId,
            @RequestHeader("X-User-Id") Long vendorId
    ) {
        return ResponseEntity.ok(bidService.getRankedBids(rfqId, vendorId));
    }

}