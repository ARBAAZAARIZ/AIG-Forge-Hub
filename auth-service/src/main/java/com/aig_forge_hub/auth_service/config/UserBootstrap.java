package com.aig_forge_hub.auth_service.config; // Use your package name

import com.aig_forge_hub.auth_service.model.User;
import com.aig_forge_hub.auth_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component // Tell Spring: "Create one copy of this class for me."
@RequiredArgsConstructor // Lombok: Creates a constructor for our tools
public class UserBootstrap implements CommandLineRunner {

    // We get a logger to print to the console
    private static final Logger LOGGER = Logger.getLogger(UserBootstrap.class.getName());

    // We need these two tools
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * This "run" method will be executed *once*
     * when the AuthService starts.
     */
    @Override
    public void run(String... args) throws Exception {

        // 1. We check if the 'users' table is empty
        if (userRepository.count() == 0) {
            LOGGER.info("No users found in database. Creating default admin user...");

            // 2. If it's empty, create a new User object
            var adminUser = User.builder()
                    .username("arbaaz")
                    .email("md.rocks788@gmail.com").
                    fullName("MD ARBAAZ ALAM")
                    // 3. CRITICAL: We MUST hash the password!
                    .password(passwordEncoder.encode("123"))
                    .role("ROLE_ADMIN")
                    .build();

            // 4. Save the new admin to the database
            userRepository.save(adminUser);

            // 5. Print a VERY clear message to the console
            LOGGER.info("====================================================");
            LOGGER.info("!!! DEFAULT ADMIN USER CREATED !!!");
            LOGGER.info("Username: arbaaz");
            LOGGER.info("Password: 123");
            LOGGER.info("Please use these credentials to log in.");
            LOGGER.info("====================================================");
        } else {

            LOGGER.info("====================================================");
            LOGGER.info("Database already contains users. Skipping admin creation.");
            LOGGER.info("!!! DEFAULT ADMIN USER CREDENTIALS !!!");
            LOGGER.info("Username: arbaaz");
            LOGGER.info("Password: 123");
            LOGGER.info("Please use these credentials to log in.");
            LOGGER.info("====================================================");
        }
    }
}