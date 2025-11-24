package com.aig_forge_hub.admin_service.repository;

import com.aig_forge_hub.admin_service.model.RfqVendor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RfqVendorRepository extends JpaRepository<RfqVendor, Long> {
    // We will add custom queries here later, like "findByVendorId"
}
