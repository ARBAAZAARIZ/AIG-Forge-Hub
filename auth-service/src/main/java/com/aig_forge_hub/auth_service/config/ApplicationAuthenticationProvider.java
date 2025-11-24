package com.aig_forge_hub.auth_service.config;


import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;


@RequiredArgsConstructor
public class ApplicationAuthenticationProvider implements AuthenticationProvider {



    private final UserDetailsService userDetailsService; // Our new UserDetailsServiceImpl
    private final PasswordEncoder passwordEncoder;     // The BCrypt bean we will create


    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {

        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        UserDetails user = userDetailsService.loadUserByUsername(username);
//        System.out.println(user);

        if(passwordEncoder.matches(password,user.getPassword())){
            //  If passwords match, return a "successful" authentication token
            // This token contains the user's details and authorities (roles)

            return new UsernamePasswordAuthenticationToken(
                    user.getUsername(),
                    null,
                    user.getAuthorities()
            );

        }else if (user == null){
            System.out.println("Invalid password");
            throw new BadCredentialsException("Invalid Username");
        }else{
            System.out.println("Invalid password");
            throw new BadCredentialsException("Invalid password");
        }



    }

    // This method tells Spring Security which kind of "Token"
    // this provider can handle. We tell it to handle the standard one.
    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
