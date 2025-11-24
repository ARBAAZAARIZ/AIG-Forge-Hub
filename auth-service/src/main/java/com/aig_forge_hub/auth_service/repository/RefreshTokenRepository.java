// This is the file: auth-service/src/main/java/.../repository/RefreshTokenRepository.java

package com.aig_forge_hub.auth_service.repository; // Use your package name

import com.aig_forge_hub.auth_service.model.RefreshToken;
import com.aig_forge_hub.auth_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // Spring Data JPA will auto-create the query "SELECT * FROM refresh_tokens WHERE token = ?"
    Optional<RefreshToken> findByToken(String token);

    // We'll use this later to delete a token by user ID (on logout)
    void deleteByUser(User user);
}