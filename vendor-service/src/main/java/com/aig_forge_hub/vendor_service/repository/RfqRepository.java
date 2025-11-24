package com.aig_forge_hub.vendor_service.repository;

import com.aig_forge_hub.vendor_service.model.Rfq;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RfqRepository extends JpaRepository<Rfq, Long> {}