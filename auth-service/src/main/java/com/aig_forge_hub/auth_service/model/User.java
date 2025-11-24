package com.aig_forge_hub.auth_service.model;


import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Data // Lombok: Creates getters, setters, toString(), equals(), etc.
@Builder // Lombok: Provides a "builder" pattern for creating objects
@NoArgsConstructor // Lombok: Creates a default constructor (needed by JPA)
@AllArgsConstructor // Lombok: Creates a constructor with all arguments
@Entity // JPA: This class is an "Entity" that maps to a database table
@Table(name = "users") // JPA: Name the table "users" in the database
public class User implements UserDetails {


    @Id
    @GeneratedValue(strategy = GenerationType.AUTO  ) // DB: Auto-increment this ID
    private Long id;

    @Column(unique = true, nullable = false)
    private String username; // DB: Must be unique and not null

    @Column(unique = false, nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email; // DB: Must be unique and not null

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role; // e.g., "ROLE_ADMIN", "ROLE_VENDOR"

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT true")
    private boolean isActive = true;

    // --- Methods required by UserDetails (for Spring Security) ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // We convert our simple "role" string into a list
        // that Spring Security understands.
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return password; // Spring Security will use this to get the hashed password
    }

    @Override
    public String getUsername() {
        return username; // Spring Security will use this to get the username
    }
    // -- We can just return 'true' for these for now --
    // (You could later use these to "lock" or "disable" users)
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.isActive;
    }

}
