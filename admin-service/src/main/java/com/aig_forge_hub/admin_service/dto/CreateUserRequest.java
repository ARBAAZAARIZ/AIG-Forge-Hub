package com.aig_forge_hub.admin_service.dto; // Use your package name

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {
    private String username;
    private String password;
    private String email;
    private String role; // e.g., "ROLE_ADMIN", "ROLE_SUB_ADMIN", "ROLE_VENDOR"
    private String fullName;

}