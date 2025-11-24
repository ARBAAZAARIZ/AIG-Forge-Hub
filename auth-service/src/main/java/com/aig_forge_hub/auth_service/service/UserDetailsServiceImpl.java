package com.aig_forge_hub.auth_service.service;

import com.aig_forge_hub.auth_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    // 4. This is the only method we need to implement for the interface
    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        // 5. We use our custom repository method from Step 4.3!
        // This will search by EITHER username or email.
        return userRepository.findByUsernameOrEmail(identifier)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found with identifier: " + identifier));
    }
}
