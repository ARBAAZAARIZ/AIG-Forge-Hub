package com.aig_forge_hub.admin_service.client;


import com.aig_forge_hub.admin_service.dto.CreateUserRequest;
import com.aig_forge_hub.admin_service.dto.UserResponse;
import com.aig_forge_hub.admin_service.dto.UserStatsDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 1. We name the client "AUTH-SERVICE"
//    This MUST match the Eureka name (which is uppercase)
@FeignClient(name = "AUTH-SERVICE")
public interface AuthServiceClient {

    //  This method *must* match the "internal register" endpoint
    //    we built in the auth-service
    //  We use the *same DTOs* we just created.
    //    Feign will serialize CreateUserRequest (admin)
    //    and auth-service will de-serialize it as InternalRegisterRequest.
    //    It works because the fields (username, password, etc.) are identical.
    @PostMapping("/auth/internal/register")
    public ResponseEntity<UserResponse>internalRegister(@RequestBody CreateUserRequest request);

    @GetMapping("/auth/internal/all-users")
    public ResponseEntity<List<UserResponse>> getAllUsers();


    @PutMapping("/auth/internal/update/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable("id") Long id,
            @RequestBody CreateUserRequest request
    );

    // --- THIS IS THE NEW "TOGGLE" METHOD ---
    @PutMapping("/auth/internal/toggle-status/{id}")
    public ResponseEntity<UserResponse> toggleUserStatus(
            @PathVariable("id") Long id
    );


    @GetMapping("/auth/internal/stats")
    ResponseEntity<UserStatsDto> getUserStats();


}
