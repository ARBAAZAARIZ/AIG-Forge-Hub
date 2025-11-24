package com.aig_forge_hub.admin_service.controller;

import com.aig_forge_hub.admin_service.client.AuthServiceClient;
import com.aig_forge_hub.admin_service.dto.DashboardStatsDto;
import com.aig_forge_hub.admin_service.dto.UserStatsDto;
import com.aig_forge_hub.admin_service.repository.RfqRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final RfqRepository rfqRepository;
    private final AuthServiceClient authServiceClient;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {

        // 1. Fetch User Stats from Auth Service
        UserStatsDto userStats = authServiceClient.getUserStats().getBody();

        // 2. Fetch RFQ Stats from Local DB
        long totalRfqs = rfqRepository.count();
        long openRfqs = rfqRepository.countByStatus("OPEN");
        long closedRfqs = rfqRepository.countByStatus("CLOSED"); // or AWARDED

        // 3. Combine into one response
        DashboardStatsDto stats = DashboardStatsDto.builder()
                .totalVendors(userStats != null ? userStats.getTotalVendors() : 0)
                .totalAdmins(userStats != null ? (userStats.getTotalAdmins() + userStats.getTotalSubAdmins()) : 0)
                .totalRfqs(totalRfqs)
                .openRfqs(openRfqs)
                .closedRfqs(closedRfqs)
                .build();

        return ResponseEntity.ok(stats);
    }
}