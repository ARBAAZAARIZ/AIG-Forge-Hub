package com.aig_forge_hub.vendor_service.model; // Use your package name

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "rfqs")
public class Rfq {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String rfqNumber;
    private String description;
    private String deliveryLocation;
    private LocalDate requiredDeliveryDate;
    private String factoryCode;
    private LocalDate bidStartDate;
    private LocalDate bidExpiryDate;
    private String contactMobile;
    private String status;
    private Long createdByAdminId;
    private LocalDateTime createdAt;

    // 1. Link to Products
    @OneToMany(mappedBy = "rfq", fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<RfqLineItem> lineItems;

    // --- 2. THIS WAS MISSING (Link to Vendors) ---
    @OneToMany(mappedBy = "rfq", fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<RfqVendor> assignedVendors;
    // ---------------------------------------------
}