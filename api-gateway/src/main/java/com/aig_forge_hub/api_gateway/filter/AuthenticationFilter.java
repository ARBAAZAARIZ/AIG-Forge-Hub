package com.aig_forge_hub.api_gateway.filter; // Use your package name

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.security.Key;
import java.util.List;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    // This is a list of "public" URLs that the bouncer will ignore
    private final List<String> publicEndpoints = List.of(
            "/auth/login",
            "/auth/refresh"
            // We do *not* make /auth/register public
    );

    // Inject the secret key from application.properties
    @Value("${jwt.secret.access-token}")
    private String ACCESS_TOKEN_SECRET;

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();

            // 1. Check if the URL is "public" (e.g., /auth/login)
            if (publicEndpoints.contains(path)) {
                // If it's public, let it pass without checking the token
                return chain.filter(exchange);
            }

            // 2. It's a "secure" URL. We MUST have a token.
            // Check if the "Authorization" header is present
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                return this.onError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
            }

            // 3. Get the token from the header (e.g., "Bearer <token>")
            String authHeader = request.getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return this.onError(exchange, "Invalid Authorization Header", HttpStatus.UNAUTHORIZED);
            }
            String token = authHeader.substring(7); // Get the token part after "Bearer "

            try {
                // 4. THIS IS THE VALIDATION
                // We validate the token using the secret key
                Claims claims = extractAllClaims(token);

                // 5. IT'S A VALID TOKEN!
                // We will add the user's data as new headers
                // so the admin-service can use it.
                ServerHttpRequest newRequest = exchange.getRequest().mutate()
                        .header("X-User-Id", claims.get("userId").toString())
                        .header("X-User-Role", claims.get("role").toString())
                        .build();

                // 6. Send the *new* request (with the extra headers) to the admin-service
                return chain.filter(exchange.mutate().request(newRequest).build());

            } catch (Exception e) {
                // 7. IT'S AN INVALID TOKEN (expired, wrong signature, etc.)
                return this.onError(exchange, "Invalid Token", HttpStatus.UNAUTHORIZED);
            }
        };
    }

    // --- Helper Methods ---

    // This method sends an error response back to the user
    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        // We could add a JSON body here, but for now, just the status is fine
        return response.setComplete();
    }

    // This gets the "signing key" from our Base64 secret
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(ACCESS_TOKEN_SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // This is the "reader" that validates the token
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public static class Config {
        // This is just an empty config class, required by the framework
    }
}