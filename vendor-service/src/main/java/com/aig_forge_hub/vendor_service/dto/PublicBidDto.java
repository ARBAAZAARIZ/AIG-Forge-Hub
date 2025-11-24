package com.aig_forge_hub.vendor_service.dto; // Use your package name

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PublicBidDto {
    private Double bidAmount;
    private LocalDateTime submittedAt;
    @JsonProperty("isMine")
    private boolean isMine; // This tells the UI: "Highlight this row!"
    private String vendorName; // "You" or "Competitor"
}