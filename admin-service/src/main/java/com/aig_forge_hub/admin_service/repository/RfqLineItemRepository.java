package com.aig_forge_hub.admin_service.repository;

import com.aig_forge_hub.admin_service.model.RfqLineItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RfqLineItemRepository extends JpaRepository<RfqLineItem, Long> {
    // We probably won't need this, as we'll save items through the parent Rfq
}
