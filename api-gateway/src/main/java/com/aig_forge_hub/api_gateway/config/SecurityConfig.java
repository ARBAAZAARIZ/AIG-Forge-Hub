// This is the file: api-gateway/src/main/java/.../config/SecurityConfig.java

package com.aig_forge_hub.api_gateway.config; // Use your package name

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebFluxSecurity // This now works, because we have the Reactive engine
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(corsSpec -> corsSpec.configurationSource(corsConfigurationSource())) // Enable our CORS bean
                .authorizeExchange(exchange -> exchange
                        // This is the "permission slip" for the preflight OPTIONS request
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // This allows your login request to pass through
                        .pathMatchers("/auth/login", "/auth/refresh").permitAll()
                        // We will change this later to be more secure
                        .anyExchange().permitAll()
                );

        return http.build();
    }

    // This is our "Permission Slip" bean
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}