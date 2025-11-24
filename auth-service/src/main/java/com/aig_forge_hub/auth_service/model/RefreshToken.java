// This is the file: auth-service/src/main/java/.../model/RefreshToken.java

package com.aig_forge_hub.auth_service.model; // Use your package name

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    // This is the actual token string.
    // We'll make it unique so we can look it up, and make it long.
    @Column(nullable = false, unique = true, length = 1024)
    private String token;

    // We link the token to a user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Instant expiryDate; // When this token expires
}