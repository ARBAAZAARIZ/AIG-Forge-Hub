// This is the file: auth-service/src/main/java/.../dto/RefreshRequest.java

package com.aig_forge_hub.auth_service.dto; // Use your package name

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefreshRequest {
    // This is the envelope for receiving a refresh token
    private String refreshToken;
}