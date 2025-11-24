package com.aig_forge_hub.admin_service.model; // Use your package name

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
@Table(name = "rfqs") // Name the table "rfqs"
@Entity // Tells Hibernate: "This class is a database table"
public class Rfq {

    @Id // This is the Primary Key
    @GeneratedValue(strategy = GenerationType.AUTO) // Tell MySQL to auto-increment it
    private Long id;

    @Column(unique = true, nullable = false)
    private String rfqNumber;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String deliveryLocation;
    private LocalDate requiredDeliveryDate;
    private String factoryCode;
    private LocalDate bidStartDate;
    private LocalDate bidExpiryDate;
    private String contactMobile;

    // e.g., "OPEN", "CLOSED", "AWARDED"
    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private Long createdByAdminId; // The ID of the admin who clicked "submit"

    @Column(updatable = false, nullable = false)
    private LocalDateTime createdAt;

    // --- This is the "Link" to the Line Items ---
    // This tells Hibernate: "One RFQ can have MANY Line Items"
    // "mappedBy = 'rfq'": Tells Hibernate that the "rfq" field in the RfqLineItem class is the "owner" of this link.
    // "cascade = CascadeType.ALL": This is the *magic*. It means "When I save this RFQ,
    //                             also automatically save all the new Line Items in this list."
    @OneToMany(mappedBy = "rfq", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<RfqLineItem> lineItems;

    // --- This is the "Link" to the Vendors ---
    // This has the same logic: "One RFQ has MANY Assigned Vendors"
    @OneToMany(mappedBy = "rfq", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<RfqVendor> assignedVendors;

    // This helper method runs *before* the RFQ is first saved
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}