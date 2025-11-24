package com.aig_forge_hub.vendor_service.dto; // Use your package name

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class BidResponseDto {
    private Long bidId;
    private String rfqNumber;
    private Double bidAmount;
    private String status;
    private LocalDateTime submittedAt;
}