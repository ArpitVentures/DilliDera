package com.dillidera.auth.controller;

import com.dillidera.auth.dto.AuthTokenResponse;
import com.dillidera.auth.dto.LoginOtpRequest;
import com.dillidera.auth.dto.LoginOtpResponse;
import com.dillidera.auth.dto.VerifyLoginOtpRequest;
import com.dillidera.auth.service.AuthenticationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private AuthController authController;

    private UUID verificationId;

    @BeforeEach
    void setUp() {
        verificationId = UUID.randomUUID();
    }

    @Test
    void requestLoginOtp_shouldReturnOk_whenRequestIsValid() {

        LoginOtpRequest request =
                new LoginOtpRequest("9876543210");

        LoginOtpResponse expectedResponse =
                new LoginOtpResponse(
                        "If the account is eligible, an OTP has been sent.",
                        "+91******3210",
                        300,
                        verificationId
                );

        when(authenticationService.requestLoginOtp(request))
                .thenReturn(expectedResponse);

        ResponseEntity<LoginOtpResponse> response =
                authController.requestLoginOtp(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(verificationId, response.getBody().verificationId());

        verify(authenticationService).requestLoginOtp(request);
    }

    @Test
    void verifyLoginOtp_shouldReturnOk_whenOtpIsValid() {

        VerifyLoginOtpRequest request =
                new VerifyLoginOtpRequest(verificationId, "123456");

        AuthTokenResponse expectedResponse =
                new AuthTokenResponse(
                        "access-token",
                        "refresh-token",
                        "Bearer",
                        900,
                        Set.of("TENANT")
                );

        when(authenticationService.verifyLoginOtp(request))
                .thenReturn(expectedResponse);

        ResponseEntity<AuthTokenResponse> response =
                authController.verifyLoginOtp(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("access-token", response.getBody().accessToken());
        assertEquals("refresh-token", response.getBody().refreshToken());
        assertEquals(Set.of("TENANT"), response.getBody().roles());

        verify(authenticationService).verifyLoginOtp(request);
    }

    @Test
    void verifyLoginOtp_shouldReturnUnauthorized_whenOtpIsInvalid() {

        VerifyLoginOtpRequest request =
                new VerifyLoginOtpRequest(verificationId, "123456");

        when(authenticationService.verifyLoginOtp(request))
                .thenReturn(null);

        ResponseEntity<AuthTokenResponse> response =
                authController.verifyLoginOtp(request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(response.getBody());

        verify(authenticationService).verifyLoginOtp(request);
    }
}
