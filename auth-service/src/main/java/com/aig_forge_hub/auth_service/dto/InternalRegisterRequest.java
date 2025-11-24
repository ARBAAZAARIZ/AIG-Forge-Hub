// This is the file: auth-service/src/main/java/.../dto/InternalRegisterRequest.java

package com.aig_forge_hub.auth_service.dto; // Use your package name

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InternalRegisterRequest {
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String role; // "ROLE_ADMIN", "ROLE_SUB_ADMIN", "ROLE_VENDOR"

}