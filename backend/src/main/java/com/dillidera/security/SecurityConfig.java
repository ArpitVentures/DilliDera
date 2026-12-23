package com.dillidera.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // API endpoints and their access rules
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/users/register"
                        ).permitAll()

                        .requestMatchers("/actuator/health").permitAll()

                        .anyRequest().authenticated()
                )

                // Stateless REST API configuration
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Disable default browser-based authentication
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                // CSRF disabled for our initial stateless API setup.
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
