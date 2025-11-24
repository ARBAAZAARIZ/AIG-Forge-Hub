package com.aig_forge_hub.admin_service.dto; // Use your package name

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RfqLineItemDto {
    // This is for one line item in the RFQ
    // It matches your plan: product name, quantity, unit
    private String productName;
    private Double requiredQuantity;
    private String unitOfMeasurement;
}