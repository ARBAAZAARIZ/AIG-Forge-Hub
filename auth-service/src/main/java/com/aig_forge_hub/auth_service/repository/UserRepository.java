package com.aig_forge_hub.auth_service.repository;

import com.aig_forge_hub.auth_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository // Tells Spring this is a Repository (a data access bean)
public interface UserRepository extends JpaRepository<User,Long> {


    // This is the "Derived Query Method" for finding a user by username.
    // It's still useful to have for other checks.
    Optional<User> findByUsername(String username);

    // This JPQL query means: "SELECT an entity 'u' FROM the 'User' entity
    // WHERE the entity's 'username' field = our 'identifier' parameter
    // OR the entity's 'email' field = our 'identifier' parameter"
    @Query("SELECT u FROM User u WHERE u.username = :identifier OR u.email = :identifier")
    Optional<User> findByUsernameOrEmail(@Param("identifier") String identifier);

    Optional<User> findByEmail(String email);

    long countByRole(String role);

}
