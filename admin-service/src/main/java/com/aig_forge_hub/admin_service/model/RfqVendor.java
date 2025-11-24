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
@Table(name = "rfq_vendors") // Name the table "rfq_vendors"
@Entity
public class RfqVendor {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    // --- This is the "Link" back to the RFQ ---
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rfq_id", nullable = false)
    @JsonBackReference
    private Rfq rfq;

    // --- These are the fields from your plan ---

    // This is just the ID. The vendor's *details*
    // are in the auth-service database.
    @Column(nullable = false)
    private Long vendorId;

    // e.g., "UNSEEN", "SEEN"
    @Column(nullable = false)
    private String notificationStatus;
}