package com.aig_forge_hub.admin_service.dto; // Use your package name

import com.aig_forge_hub.admin_service.model.Rfq;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RfqListResponseDto {
    // This is the "lightweight" data for the cards
    private Long id;
    private String rfqNumber;
    private String description;
    private String status;
    private LocalDate bidExpiryDate;
    private int totalVendors;
    private int totalProducts;

    // This is a "helper" method to convert our real RFQ into this "lightweight" DTO
    public static RfqListResponseDto fromEntity(Rfq rfq) {
        RfqListResponseDto dto = new RfqListResponseDto();
        dto.setId(rfq.getId());
        dto.setRfqNumber(rfq.getRfqNumber());
        dto.setDescription(rfq.getDescription());
        dto.setStatus(rfq.getStatus());
        dto.setBidExpiryDate(rfq.getBidExpiryDate());

        // This stops "lazy loading" errors
        dto.setTotalVendors(rfq.getAssignedVendors() != null ? rfq.getAssignedVendors().size() : 0);
        dto.setTotalProducts(rfq.getLineItems() != null ? rfq.getLineItems().size() : 0);

        return dto;
    }



}