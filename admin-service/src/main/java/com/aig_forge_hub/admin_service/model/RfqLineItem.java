package com.aig_forge_hub.admin_service.model; // Use your package name

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "rfq_line_items") // Name the table "rfq_line_items"
@Entity
public class RfqLineItem {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    // --- This is the "Link" back to the RFQ ---
    // This tells Hibernate: "MANY Line Items can belong to ONE RFQ"
    // This is the "owner" side of the relationship.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rfq_id", nullable = false)
    @JsonBackReference
    private Rfq rfq;

    // --- These are the fields from your plan ---
    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private Double requiredQuantity;

    @Column(nullable = false)
    private String unitOfMeasurement;
}