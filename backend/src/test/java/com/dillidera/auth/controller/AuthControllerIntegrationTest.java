package com.dillidera.auth.controller;

import com.dillidera.auth.dto.AuthTokenResponse;
import com.dillidera.auth.dto.LoginOtpResponse;
import com.dillidera.auth.filter.JwtAuthenticationFilter;
import com.dillidera.auth.service.AuthenticationService;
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

import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private AuthenticationService authenticationService;

    private final UUID verificationId = UUID.randomUUID();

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
    void requestLoginOtp_shouldReturnOk_whenPhoneNumberIsValid() throws Exception {

        when(authenticationService.requestLoginOtp(any()))
                .thenReturn(
                        new LoginOtpResponse(
                                "If the account is eligible, an OTP has been sent.",
                                "+91******3210",
                                300,
                                verificationId
                        )
                );

        mockMvc.perform(post("/api/v1/auth/login/request-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "phoneNumber": "9876543210"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationId")
                        .value(verificationId.toString()))
                .andExpect(jsonPath("$.maskedPhoneNumber")
                        .value("+91******3210"))
                .andExpect(jsonPath("$.expiresInSeconds").value(300));
    }

    @Test
    void requestLoginOtp_shouldReturnBadRequest_whenPhoneNumberIsInvalid() throws Exception {

        mockMvc.perform(post("/api/v1/auth/login/request-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "phoneNumber": "12345"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void requestLoginOtp_shouldReturnBadRequest_whenPhoneNumberIsMissing() throws Exception {

        mockMvc.perform(post("/api/v1/auth/login/request-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void verifyLoginOtp_shouldReturnOk_whenOtpIsValid() throws Exception {

        when(authenticationService.verifyLoginOtp(any()))
                .thenReturn(
                        new AuthTokenResponse(
                                "test-access-token",
                                "test-refresh-token",
                                "Bearer",
                                900,
                                Set.of("TENANT")
                        )
                );

        mockMvc.perform(post("/api/v1/auth/login/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "verificationId": "%s",
                                    "otp": "123456"
                                }
                                """.formatted(verificationId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken")
                        .value("test-access-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresInSeconds").value(900))
                .andExpect(jsonPath("$.roles[0]").value("TENANT"));
    }

    @Test
    void verifyLoginOtp_shouldReturnUnauthorized_whenOtpIsInvalid() throws Exception {

        when(authenticationService.verifyLoginOtp(any()))
                .thenReturn(null);

        mockMvc.perform(post("/api/v1/auth/login/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "verificationId": "%s",
                                    "otp": "123456"
                                }
                                """.formatted(verificationId)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void verifyLoginOtp_shouldReturnBadRequest_whenOtpFormatIsInvalid() throws Exception {

        mockMvc.perform(post("/api/v1/auth/login/verify-otp")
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
    void verifyLoginOtp_shouldReturnBadRequest_whenVerificationIdIsInvalid() throws Exception {

        mockMvc.perform(post("/api/v1/auth/login/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "verificationId": "invalid-uuid",
                                    "otp": "123456"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void verifyLoginOtp_shouldReturnBadRequest_whenVerificationIdIsMissing() throws Exception {

        mockMvc.perform(post("/api/v1/auth/login/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "otp": "123456"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
