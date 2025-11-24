
package com.aig_forge_hub.auth_service.config; // Use your package name

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // 1. This is the new module that understands LocalDateTime
        mapper.registerModule(new JavaTimeModule());

        // 2. This tells it to write dates as text (like "2025-11-15T01:00:00")
        //    instead of as a number (timestamp).
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        return mapper;
    }
}