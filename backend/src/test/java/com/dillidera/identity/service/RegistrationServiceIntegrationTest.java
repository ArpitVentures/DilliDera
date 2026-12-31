package com.dillidera.identity.service;

import com.dillidera.identity.dto.RegisterUserRequest;
import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.entity.InitialAccountType;
import com.dillidera.identity.entity.User;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.identity.repository.UserRoleRepository;
import com.dillidera.verification.entity.VerificationOtp;
import com.dillidera.verification.repository.VerificationOtpRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@ActiveProfiles("dev")
@Execution(ExecutionMode.SAME_THREAD)
class RegistrationServiceIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18.6");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {

        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private VerificationOtpRepository verificationOtpRepository;

    @Test
    void register_shouldPersistUserRolesAndOtp() {

        RegisterUserRequest request = new RegisterUserRequest(
                "Arpit Srivastava",
                "9876543210",
                "arpit.integration@example.com",
                Set.of(
                        InitialAccountType.HOME_SEEKER,
                        InitialAccountType.PROPERTY_OWNER
                )
        );

        var response = registrationService.register(request);

        User savedUser = userRepository.findById(response.userId())
                .orElseThrow();

        assertThat(savedUser.getFullName())
                .isEqualTo("Arpit Srivastava");

        assertThat(savedUser.getPhoneNumber())
                .isEqualTo("+919876543210");

        assertThat(savedUser.getAccountStatus())
                .isEqualTo(AccountStatus.PENDING_VERIFICATION);

        assertThat(userRoleRepository.findAll())
                .filteredOn(userRole ->
                        userRole.getUser().getId().equals(savedUser.getId()))
                .hasSize(2);

        VerificationOtp savedOtp =
                verificationOtpRepository.findById(response.verificationId())
                        .orElseThrow();

        assertThat(savedOtp.getUserId())
                .isEqualTo(savedUser.getId());

        assertThat(savedOtp.getPurpose())
                .isEqualTo("PHONE_VERIFICATION");

        assertThat(savedOtp.getOtpHash())
                .isNotBlank();

        assertThat(savedOtp.getExpiresAt())
                .isNotNull();
    }
}