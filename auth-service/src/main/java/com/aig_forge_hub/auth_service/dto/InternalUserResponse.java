package com.aig_forge_hub.auth_service.dto; // Use your package name

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalUserResponse {
    // This is a "safe" object. No password!
    private Long id;
    private String username;
    private String email;
    private String role;
    private String fullName;
    private boolean isActive;
}