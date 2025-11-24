package com.aig_forge_hub.admin_service.dto; // Use your package name

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    // This is a "safe" object to send back. No password!
    private Long id;
    private String username;
    private String email;
    private String role;
    private String fullName;
    private boolean isActive;
}