package com.aig_forge_hub.admin_service.dto;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserStatsDto {
    private long totalVendors;
    private long totalAdmins;
    private long totalSubAdmins;
}