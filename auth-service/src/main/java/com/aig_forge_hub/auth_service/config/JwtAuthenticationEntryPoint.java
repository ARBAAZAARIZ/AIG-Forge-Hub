package com.aig_forge_hub.auth_service.config; // Use your package name

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    // We no longer need ObjectMapper injected

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException { // Note the added ServletException

        // Check if it's the specific error we want to customize
        if (authException instanceof BadCredentialsException) {

            // Set the 401 status *on the response*
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

            System.out.println("BadCredentialsException");

            // This is the fix:
            // FORWARD the request to our new, clean ErrorController endpoint.
            // Spring will handle this as a new request, which *will* use ResponseEntity.
            request.getRequestDispatcher("/error/auth-failure").forward(request, response);

        }else if(authException instanceof UsernameNotFoundException){
            // Set the 401 status *on the response*
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

            // This is the fix:
            // FORWARD the request to our new, clean ErrorController endpoint.
            // Spring will handle this as a new request, which *will* use ResponseEntity.
            request.getRequestDispatcher("/error/auth-failure").forward(request, response);
        }


        else {
            // For all other errors
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized access.");
        }
    }
}