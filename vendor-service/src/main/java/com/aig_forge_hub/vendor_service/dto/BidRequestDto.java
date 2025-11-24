package com.aig_forge_hub.vendor_service.dto; // Use your package name

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class BidRequestDto {
    private Long rfqId;
    private Double bidAmount;
    private LocalDate expectedDeliveryDate;
    private String notes;
}