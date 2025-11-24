package com.aig_forge_hub.auth_service.controller; // Use your package name

import com.aig_forge_hub.auth_service.dto.*;
import com.aig_forge_hub.auth_service.model.User;
import com.aig_forge_hub.auth_service.repository.UserRepository;
import com.aig_forge_hub.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Tells Spring this is a "reception desk" that handles web requests
@RequestMapping("/auth") // Tells Spring to make *all* URLs in this class start with "/auth"
@RequiredArgsConstructor // Lombok: Creates a constructor for our "final" AuthService
public class AuthController {

    // We only need one tool: the "brain"
    private final AuthService authService;
    private final UserRepository userRepository;


    /**
     * This method creates the "login" endpoint.
     * It listens for a POST request to "/auth/login".
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            // @RequestBody tells Spring to take the JSON from the user's
            // request and turn it into our "LoginRequest" envelope.
            @RequestBody LoginRequest request
    ) {
        // 1. Pass the "request envelope" to the "brain" (AuthService)
        // 2. The "brain" does all the work and gives us a "response envelope"
        // 3. We use ResponseEntity.ok() to send a "200 OK" status
        //    with the "response envelope" (which contains the tokens).
        return ResponseEntity.ok(authService.login(request));
    }

    // --- 2. THIS IS THE NEW ENDPOINT ---
    /**
     * This method creates the "refresh" endpoint.
     * It listens for a POST request to "/auth/refresh".
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @RequestBody RefreshRequest request
    ) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    /**
     * This endpoint is for *internal service-to-service* communication ONLY.
     * It is NOT exposed via the API Gateway.
     * The admin-service will call this to create a new user.
     */
    @PostMapping("/internal/register")
    public ResponseEntity<User> internalRegister(
            @RequestBody InternalRegisterRequest request
    ) {
        // We return the created User object (without the password)
        User newUser = authService.internalRegisterUser(request);
        return ResponseEntity.ok(newUser);
    }

    // It must *exactly* match the new endpoint in the auth-service
    @GetMapping("/internal/all-users")
    public ResponseEntity<List<InternalUserResponse>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
        // (Note: It's OK that we use UserResponse DTO here.
        // As long as the *fields* match, Feign will map it correctly.)
    }


    @PutMapping("/internal/update/{id}")
    public ResponseEntity<User> internalUpdateUSer(
            @PathVariable Long id,
            @RequestBody InternalRegisterRequest request
    ){
        return ResponseEntity.ok(authService.internalUpdateUser(id, request));
    }

    // --- THIS IS THE NEW "TOGGLE" ENDPOINT ---
    @PutMapping("/internal/toggle-status/{id}")
    public ResponseEntity<User> internalToggleUserStatus(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(authService.internalToggleUserStatus(id));
    }

    @GetMapping("/internal/stats")
    public ResponseEntity<UserStatsDto> getUserStats() {
        return ResponseEntity.ok(UserStatsDto.builder()
                .totalVendors(userRepository.countByRole("ROLE_VENDOR"))
                .totalAdmins(userRepository.countByRole("ROLE_ADMIN"))
                .totalSubAdmins(userRepository.countByRole("ROLE_SUB_ADMIN"))
                .build());
    }

}