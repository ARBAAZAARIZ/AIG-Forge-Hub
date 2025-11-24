package com.aig_forge_hub.admin_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardStatsDto {
    // From Auth Service
    private long totalVendors;
    private long totalAdmins;

    // From Admin Service
    private long totalRfqs;
    private long openRfqs;
    private long closedRfqs;
}