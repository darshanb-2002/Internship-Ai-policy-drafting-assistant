package com.internship.tool.config;

import com.internship.tool.repository.UserRepository;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Test-only security configuration
 * This bypasses authentication and mocks repository dependencies
 * so @WebMvcTest(AuthController.class) loads successfully.
 */
@TestConfiguration
public class TestSecurityConfig {

    /**
     * Disable all security checks for controller tests
     */
    @Bean
    @Primary
    public SecurityFilterChain testFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }

    /**
     * Fake AuthenticationManager
     */
    @Bean
    @Primary
    public AuthenticationManager authenticationManager() {
        return authentication -> authentication;
    }

    /**
     * Mock UserRepository because JwtFilter depends on it
     */
    @Bean
    @Primary
    public UserRepository userRepository() {
        return Mockito.mock(UserRepository.class);
    }
}