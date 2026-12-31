package com.dillidera.security;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MethodSecurityTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withUserConfiguration(TestSecurityConfiguration.class);

    @Test
    void propertyOwnerCanAccessOwnerOperation() {
        contextRunner.run(context -> {
            authenticate("PROPERTY_OWNER");

            try {
                PropertyOperations operations =
                        context.getBean(PropertyOperations.class);

                assertThat(operations.ownerOperation())
                        .isEqualTo("Allowed");
            } finally {
                SecurityContextHolder.clearContext();
            }
        });
    }

    @Test
    void tenantCannotAccessOwnerOperation() {
        contextRunner.run(context -> {
            authenticate("TENANT");

            try {
                PropertyOperations operations =
                        context.getBean(PropertyOperations.class);

                assertThrows(
                        AccessDeniedException.class,
                        operations::ownerOperation
                );
            } finally {
                SecurityContextHolder.clearContext();
            }
        });
    }

    @Test
    void dualRoleUserCanAccessOwnerOperation() {
        contextRunner.run(context -> {
            authenticate("TENANT", "PROPERTY_OWNER");

            try {
                PropertyOperations operations =
                        context.getBean(PropertyOperations.class);

                assertThat(operations.ownerOperation())
                        .isEqualTo("Allowed");
            } finally {
                SecurityContextHolder.clearContext();
            }
        });
    }

    private void authenticate(String... authorities) {
        var grantedAuthorities = Arrays.stream(authorities)
                .map(SimpleGrantedAuthority::new)
                .toList();

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "test-user",
                        null,
                        grantedAuthorities
                );

        var securityContext =
                SecurityContextHolder.createEmptyContext();

        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Configuration
    @EnableMethodSecurity
    static class TestSecurityConfiguration {

        @Bean
        PropertyOperations propertyOperations() {
            return new PropertyOperations();
        }
    }

    static class PropertyOperations {

        @org.springframework.security.access.prepost.PreAuthorize(
                "hasAuthority('PROPERTY_OWNER')"
        )
        public String ownerOperation() {
            return "Allowed";
        }
    }
}
