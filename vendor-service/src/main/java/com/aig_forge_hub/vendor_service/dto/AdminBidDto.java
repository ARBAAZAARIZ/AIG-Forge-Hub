package com.aig_forge_hub.vendor_service.dto; // Use your package name

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class AdminBidDto {
    private Long id;
    private Long vendorId;
    // We will need to fetch the vendor name from auth-service,
    // OR we can store the name in the bid/rfq_vendor table for easier access.
    // For now, let's assume we pass the ID and let Admin resolve it or just show ID.
    private Double bidAmount;
    private LocalDate expectedDeliveryDate;
    private String notes;
    private String status; // PENDING, ACCEPTED, REJECTED
    private LocalDateTime submittedAt;
}