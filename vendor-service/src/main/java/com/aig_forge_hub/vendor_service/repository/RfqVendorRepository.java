package com.aig_forge_hub.vendor_service.repository;

import com.aig_forge_hub.vendor_service.model.RfqVendor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RfqVendorRepository extends JpaRepository<RfqVendor, Long> {
    // "Find all RFQ assignments for THIS vendor"
    List<RfqVendor> findByVendorId(Long vendorId);
}