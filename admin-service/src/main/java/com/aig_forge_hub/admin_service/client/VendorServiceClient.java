package com.aig_forge_hub.admin_service.client; // Use your package name

import com.aig_forge_hub.admin_service.dto.VendorBidDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.List;

// This MUST match the name in Eureka (VENDOR-SERVICE)
@FeignClient(name = "VENDOR-SERVICE")
public interface VendorServiceClient {

    // 1. Get Bids
    @GetMapping("/vendor/internal/bids/rfq/{rfqId}")
    ResponseEntity<List<VendorBidDto>> getBidsForRfq(@PathVariable("rfqId") Long rfqId);

    // 2. Award Bid
    @PutMapping("/vendor/internal/bids/rfq/{rfqId}/award/{bidId}")
    ResponseEntity<Void> awardBid(@PathVariable("rfqId") Long rfqId, @PathVariable("bidId") Long bidId);
}