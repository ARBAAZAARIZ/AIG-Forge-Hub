// This is the file: auth-service/src/main/java/.../service/AuthService.java

package com.aig_forge_hub.auth_service.service; // Use your package name

import com.aig_forge_hub.auth_service.dto.*;
import com.aig_forge_hub.auth_service.model.RefreshToken; // <-- 2. NEW IMPORT
import com.aig_forge_hub.auth_service.model.User;
import com.aig_forge_hub.auth_service.repository.RefreshTokenRepository; // <-- 3. NEW IMPORT
import com.aig_forge_hub.auth_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value; // <-- 4. NEW IMPORT
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <-- 5. NEW IMPORT

import java.time.Instant; // <-- 6. NEW IMPORT
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenRepository refreshTokenRepository; // <-- 7. INJECT REPO
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    @Value("${jwt.expiration.refresh-token-ms}")
    private long REFRESH_TOKEN_EXPIRATION; // <-- 8. INJECT EXPIRATION

    /**
     * Handles user login.
     * We add @Transactional so that if saving the refresh token fails,
     * the whole login operation is rolled back.
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getIdentifier(),
                        request.getPassword()
                )
        );

        var user = userRepository.findByUsernameOrEmail(request.getIdentifier())
                .orElseThrow(() -> new RuntimeException("Error: User not found after authentication"));

        var accessToken = jwtService.generateAccessToken(user);

        // --- THIS IS THE NEW LOGIC ---
        // 9. When we log in, we delete any old refresh tokens for this user
        refreshTokenRepository.deleteByUser(user);

        // 10. Create a new, secure refresh token and save it to the DB
        var refreshToken = RefreshToken.builder()
                .user(user)
                .token(jwtService.generateRefreshToken(user)) // A simple, secure, random token
                .expiryDate(Instant.now().plusMillis(REFRESH_TOKEN_EXPIRATION))
                .build();
        refreshTokenRepository.save(refreshToken);
        // -----------------------------

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken()) // 11. Send the *string* version of the token
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }

    /**
     * Handles the "Silent Refresh"
     * This is our new method for the /auth/refresh endpoint.
     */
    public AuthResponse refreshToken(RefreshRequest request) {
        // 1. Find the token in our database
        var refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        // 2. Check if the token is expired
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken); // Clean up the expired token
            throw new RuntimeException("Refresh token is expired");
        }

        // 3. If we are here, the token is valid!
        // Get the associated user and generate a *new* Access Token.
        var user = refreshToken.getUser();
        var accessToken = jwtService.generateAccessToken(user);

        // 4. Return the *new* access token (and the same refresh token)
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }


    /**
     * Creates a new user in the database.
     * This is called *internally* by the admin-service.
     * It does NOT generate tokens, it just creates the user.
     */
    public User internalRegisterUser(InternalRegisterRequest request){

        //  Check if username already exists
        if(userRepository.findByUsername(request.getUsername()).isPresent()){
            throw new RuntimeException("User already exists");
        }

        //  Create the user object
        var user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();


//    Save the new user to the database and return them
        return userRepository.save(user);

    }

    public List<InternalUserResponse> getAllUsers(){
        List<User> users = userRepository.findAll();

        List<InternalUserResponse> internalUserResponses= users
                .stream()
                .map(u-> {
                    return modelMapper.map(u,InternalUserResponse.class);
                }).toList();

        return  internalUserResponses;

    }


    @Transactional
    public User internalUpdateUser(Long userId, InternalRegisterRequest request) {
        // 1. Find the user we need to edit
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Update all the "safe" fields
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        user.setFullName(request.getFullName());

        // 3. IMPORTANT: Only update the password *if* a new one was provided
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        // 4. Save and return the updated user
        return userRepository.save(user);
    }

    // --- THIS IS THE  "TOGGLE" METHOD ---
    @Transactional
    public User internalToggleUserStatus(Long userId) {
        // 1. Find the user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Flip their status
        user.setActive(!user.isActive());

        // 3. Save and return
        return userRepository.save(user);
    }

}