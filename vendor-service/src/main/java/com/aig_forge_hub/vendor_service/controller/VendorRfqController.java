package com.aig_forge_hub.vendor_service.controller; // Use your package name

import com.aig_forge_hub.vendor_service.dto.VendorRfqListItemDto;
import com.aig_forge_hub.vendor_service.model.Rfq;
import com.aig_forge_hub.vendor_service.service.VendorRfqService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendor/rfqs")
@RequiredArgsConstructor
public class VendorRfqController {

    private final VendorRfqService vendorRfqService;

    /**
     * GET /api/vendor/rfqs
     * Returns the "Inbox" (list of assigned RFQs).
     */
    @GetMapping
    public ResponseEntity<List<VendorRfqListItemDto>> getMyRfqs(
            // The Gateway Bouncer provides this ID
            @RequestHeader("X-User-Id") Long vendorId
    ) {
        return ResponseEntity.ok(vendorRfqService.getVendorInbox(vendorId));
    }

    /**
     * GET /api/vendor/rfqs/{id}
     * Returns full details and marks as SEEN.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Rfq> getRfqDetails(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long vendorId
    ) {
        return ResponseEntity.ok(vendorRfqService.getRfqDetails(id, vendorId));
    }
}