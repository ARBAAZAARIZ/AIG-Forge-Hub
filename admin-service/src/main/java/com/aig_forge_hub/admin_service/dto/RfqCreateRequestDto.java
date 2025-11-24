package com.aig_forge_hub.admin_service.dto; // Use your package name

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
public class RfqCreateRequestDto {

    // --- Header Details (from your plan) ---
    private String description;
    private String deliveryLocation;
    private LocalDate requiredDeliveryDate;
    private String factoryCode;
    private LocalDate bidExpiryDate;
    private String contactMobile;

    // --- Child Lists (from your plan) ---

    // This is the list of products (using the DTO from above)
    private List<RfqLineItemDto> lineItems;

    // This is the list of vendor IDs to send it to
    private List<Long> vendorIds;
}