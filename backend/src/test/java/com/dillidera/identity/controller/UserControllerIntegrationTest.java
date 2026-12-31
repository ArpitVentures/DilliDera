package com.dillidera.identity.controller;

import com.dillidera.auth.filter.JwtAuthenticationFilter;
import com.dillidera.identity.dto.RegistrationResponse;
import com.dillidera.identity.dto.ResendOtpResponse;
import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.service.OtpResendService;
import com.dillidera.identity.service.PhoneVerificationService;
import com.dillidera.identity.service.RegistrationService;
import com.dillidera.security.SecurityConfig;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private RegistrationService registrationService;

    @MockitoBean
    private PhoneVerificationService phoneVerificationService;

    @MockitoBean
    private OtpResendService otpResendService;

    private final UUID userId = UUID.randomUUID();
    private final UUID verificationId = UUID.randomUUID();
    private final UUID newVerificationId = UUID.randomUUID();

    @BeforeEach
    void setUp() throws Exception {
        doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
    }

    @Test
    void register_shouldReturnCreated_whenRequestIsValid() throws Exception {

        when(registrationService.register(
                org.mockito.ArgumentMatchers.any()
        )).thenReturn(
                new RegistrationResponse(
                        userId,
                        verificationId,
                        "+91******3210",
                        300,
                        AccountStatus.PENDING_VERIFICATION
                )
        );

        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fullName": "Arpit Srivastava",
                                    "phoneNumber": "9876543210",
                                    "email": "arpit@example.com",
                                    "accountTypes": ["HOME_SEEKER", "PROPERTY_OWNER"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.verificationId").value(verificationId.toString()))
                .andExpect(jsonPath("$.accountStatus").value("PENDING_VERIFICATION"));
    }

    @Test
    void register_shouldReturnBadRequest_whenFullNameIsMissing() throws Exception {

        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "phoneNumber": "9876543210",
                                    "email": "arpit@example.com",
                                    "accountTypes": ["HOME_SEEKER"]
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_shouldReturnBadRequest_whenPhoneNumberIsInvalid() throws Exception {

        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fullName": "Arpit Srivastava",
                                    "phoneNumber": "12345",
                                    "email": "arpit@example.com",
                                    "accountTypes": ["HOME_SEEKER"]
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_shouldReturnBadRequest_whenAccountTypesAreMissing() throws Exception {

        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fullName": "Arpit Srivastava",
                                    "phoneNumber": "9876543210",
                                    "email": "arpit@example.com"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void verifyPhone_shouldReturnOk_whenOtpIsValid() throws Exception {

        when(phoneVerificationService.verifyPhone(verificationId, "123456"))
                .thenReturn(true);

        mockMvc.perform(post("/api/v1/users/verify-phone")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "verificationId": "%s",
                                    "otp": "123456"
                                }
                                """.formatted(verificationId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountStatus").value("ACTIVE"));
    }

    @Test
    void verifyPhone_shouldReturnBadRequest_whenOtpIsInvalid() throws Exception {

        when(phoneVerificationService.verifyPhone(verificationId, "123456"))
                .thenReturn(false);

        mockMvc.perform(post("/api/v1/users/verify-phone")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "verificationId": "%s",
                                    "otp": "123456"
                                }
                                """.formatted(verificationId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.accountStatus").value("PENDING_VERIFICATION"));
    }

    @Test
    void verifyPhone_shouldReturnBadRequest_whenOtpFormatIsInvalid() throws Exception {

        mockMvc.perform(post("/api/v1/users/verify-phone")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "verificationId": "%s",
                                    "otp": "123"
                                }
                                """.formatted(verificationId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void resendOtp_shouldReturnOk_whenRequestIsValid() throws Exception {

        when(otpResendService.resendOtp(verificationId))
                .thenReturn(
                        new ResendOtpResponse(
                                "A new verification code has been sent",
                                newVerificationId,
                                "+91******3210",
                                300
                        )
                );

        mockMvc.perform(post("/api/v1/users/resend-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "verificationId": "%s"
                                }
                                """.formatted(verificationId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationId").value(newVerificationId.toString()))
                .andExpect(jsonPath("$.phoneNumber").value("+91******3210"))
                .andExpect(jsonPath("$.expiresInSeconds").value(300));
    }

    @Test
    void resendOtp_shouldReturnBadRequest_whenVerificationIdIsMissing() throws Exception {

        mockMvc.perform(post("/api/v1/users/resend-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void resendOtp_shouldReturnBadRequest_whenVerificationIdIsInvalid() throws Exception {

        mockMvc.perform(post("/api/v1/users/resend-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "verificationId": "invalid-uuid"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}