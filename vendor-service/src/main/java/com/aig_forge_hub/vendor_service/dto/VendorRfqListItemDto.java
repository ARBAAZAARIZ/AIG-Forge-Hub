package com.aig_forge_hub.vendor_service.dto; // Use your package name

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class VendorRfqListItemDto {
    // RFQ Details
    private Long rfqId;
    private String rfqNumber;
    private String description;
    private LocalDate bidExpiryDate;
    private String status; // OPEN/CLOSED

    // Personal Vendor Details
    private String notificationStatus; // "UNSEEN" or "SEEN"
    private boolean hasBid; // "True" if they already placed a bid (we'll add this logic)
}