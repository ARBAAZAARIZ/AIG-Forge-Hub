package com.aig_forge_hub.auth_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserStatsDto {
    private long totalVendors;
    private long totalAdmins;
    private long totalSubAdmins;
}