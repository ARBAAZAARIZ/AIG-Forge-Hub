package com.aig_forge_hub.auth_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {

    // Status code (e.g., 401)
    private int status;

    // Detailed error message
    private String message;

    // Timestamp for when the error occurred
    private LocalDateTime timestamp;
}
