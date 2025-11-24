package com.aig_forge_hub.auth_service.controller; // Use your package name

import com.aig_forge_hub.auth_service.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/error") // All endpoints in this class start with /error
public class ErrorController {

    /**
     * This endpoint is specifically for failed authentications.
     * It builds and returns our clean ErrorResponse DTO.
     */
    @PostMapping("/auth-failure") // We'll use POST to match the original login attempt
    public ResponseEntity<ErrorResponse> handleAuthFailure() {

        ErrorResponse errorDetails = ErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value()) // 401
                .message("Invalid username or password.")
                .timestamp(LocalDateTime.now())
                .build();


        System.out.println(errorDetails);

        // We use ResponseEntity, which Spring knows how to handle correctly
        // and will serialize our Java 8 Time object.
        return new ResponseEntity<>(errorDetails, HttpStatus.UNAUTHORIZED);
    }
}