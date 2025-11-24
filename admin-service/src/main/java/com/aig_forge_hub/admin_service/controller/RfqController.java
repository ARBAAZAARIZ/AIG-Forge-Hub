package com.aig_forge_hub.admin_service.controller;


import com.aig_forge_hub.admin_service.dto.RfqCreateRequestDto;
import com.aig_forge_hub.admin_service.dto.RfqListResponseDto;
import com.aig_forge_hub.admin_service.dto.VendorBidDto;
import com.aig_forge_hub.admin_service.model.Rfq;
import com.aig_forge_hub.admin_service.service.RfqService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequiredArgsConstructor
@RequestMapping("/api/admin/rfq") // This is the base URL for all RFQ APIs
@RestController
public class RfqController {



    private final RfqService rfqService;


    @PostMapping("/create")
    public ResponseEntity<Rfq> createRfq(
            @RequestBody RfqCreateRequestDto requestDto,
            @RequestHeader("X-User-Id") Long adminId
            ){
        Rfq newRfq = rfqService.createRfq(requestDto, adminId);
        return ResponseEntity.ok(newRfq);
    }

    @GetMapping("/all")
    public ResponseEntity<List<RfqListResponseDto>> getAllRfqs() {
        // The "Bouncer" (gateway) will protect this route automatically
        return ResponseEntity.ok(rfqService.getAllRfqs());
    }

    @GetMapping("/{rfqId}/bids")
    public ResponseEntity<List<VendorBidDto>> getBids(@PathVariable Long rfqId) {
        return ResponseEntity.ok(rfqService.getBidsForRfq(rfqId));
    }

    // --- 2. Award Endpoint ---
    @PutMapping("/{rfqId}/award/{bidId}")
    public ResponseEntity<String> awardRfq(
            @PathVariable Long rfqId,
            @PathVariable Long bidId
    ) {
        rfqService.awardRfq(rfqId, bidId);
        return ResponseEntity.ok("RFQ Awarded successfully");
    }

}
