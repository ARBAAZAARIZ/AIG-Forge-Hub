package com.aig_forge_hub.admin_service.repository;


import com.aig_forge_hub.admin_service.model.Rfq;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RfqRepository extends JpaRepository<Rfq, Long> {
    // We will add custom queries here later, like "findByStatus"

    long countByStatus(String status);
}