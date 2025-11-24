package com.aig_forge_hub.auth_service.service;

import com.aig_forge_hub.auth_service.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service // Tells Spring this is a "Service" class (a bean)
public class JwtService {



    // We are "injecting" the values from our application.properties file

    @Value("${jwt.secret.access-token}")
    private String ACCESS_TOKEN_SECRET;

    @Value("${jwt.secret.refresh-token}")
    private String REFRESH_TOKEN_SECRET;

    @Value("${jwt.expiration.access-token-ms}")
    private long ACCESS_TOKEN_EXPIRATION;

    @Value("${jwt.expiration.refresh-token-ms}")
    private long REFRESH_TOKEN_EXPIRATION;

    // --- Public Methods for our AuthService to use ---

    public String extractUsername(String token) {
        // Extracts the "subject" (which is our username) from the token
        return extractClaim(token, ACCESS_TOKEN_SECRET, Claims::getSubject);
    }

    public String extractUsernameFromRefreshToken(String token) {
        return extractClaim(token, REFRESH_TOKEN_SECRET, Claims::getSubject);
    }

    public String generateAccessToken(User user) {
        // We can add extra information ("claims") to the token, like the user's role
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());
        claims.put("userId", user.getId());

        return buildToken(claims, user, ACCESS_TOKEN_SECRET, ACCESS_TOKEN_EXPIRATION);
    }

    public String generateRefreshToken(User user) {
        // Refresh tokens are simple. They don't need extra claims.
        return buildToken(new HashMap<>(), user, REFRESH_TOKEN_SECRET, REFRESH_TOKEN_EXPIRATION);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        // Checks if the username in the token matches the user AND if the token is expired
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token, ACCESS_TOKEN_SECRET);
    }

    public boolean isRefreshTokenValid(String token) {
        return !isTokenExpired(token, REFRESH_TOKEN_SECRET);
    }

    // --- Private Helper Methods ---

    private String buildToken(Map<String, Object> extraClaims, User user, String secretKey, long expiration) {
        return Jwts.builder()
                .setClaims(extraClaims) // Add our "role" and "userId"
                .setSubject(user.getUsername()) // Set the "subject" as the username
                .setIssuedAt(new Date(System.currentTimeMillis())) // Set "issued at" time
                .setExpiration(new Date(System.currentTimeMillis() + expiration)) // Set expiration time
                .signWith(getSignInKey(secretKey), SignatureAlgorithm.HS256) // Sign it with our secret key
                .compact();
    }


    private boolean isTokenExpired(String token, String secretKey) {
        return extractExpiration(token, secretKey).before(new Date());
    }

    private Date extractExpiration(String token, String secretKey) {
        return extractClaim(token, secretKey, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, String secretKey, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token, secretKey);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token, String secretKey) {
        // This method parses the token and verifies its signature
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey(secretKey))
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSignInKey(String secret) {
        // Decodes our Base64 secret (from properties) into a real signing key
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }


}
