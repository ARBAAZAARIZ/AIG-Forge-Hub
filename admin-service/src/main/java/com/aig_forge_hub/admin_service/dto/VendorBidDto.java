package com.aig_forge_hub.admin_service.dto; // Use your package name

import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class VendorBidDto {
    private Long id;
    private Long vendorId;
    private Double bidAmount;
    private LocalDate expectedDeliveryDate;
    private String notes;
    private String status;
    private LocalDateTime submittedAt;

    // We will add "vendorName" here later if we want to
    // fetch it from auth-service, but for now let's get the raw data working.
}