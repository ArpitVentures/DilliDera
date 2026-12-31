package com.dillidera.identity.controller;

import com.dillidera.identity.dto.RegistrationResponse;
import com.dillidera.identity.dto.PhoneVerificationResponse;
import com.dillidera.identity.dto.ResendOtpResponse;
import com.dillidera.identity.dto.RegisterUserRequest;
import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.entity.InitialAccountType;
import com.dillidera.identity.dto.VerifyPhoneRequest;
import com.dillidera.identity.dto.ResendOtpRequest;

import java.util.Set;

import com.dillidera.identity.service.RegistrationService;
import com.dillidera.identity.service.PhoneVerificationService;
import com.dillidera.identity.service.OtpResendService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private RegistrationService registrationService;

    @Mock
    private PhoneVerificationService phoneVerificationService;

    @Mock
    private OtpResendService otpResendService;

    @InjectMocks
    private UserController userController;

    private UUID userId;
    private UUID verificationId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        verificationId = UUID.randomUUID();
    }

    @Test
    void registerUser_shouldReturnCreated_whenRegistrationIsSuccessful() {

        RegisterUserRequest request = new RegisterUserRequest(
                "Arpit Srivastava",
                "9876543210",
                "arpit@example.com",
                Set.of(
                        InitialAccountType.HOME_SEEKER,
                        InitialAccountType.PROPERTY_OWNER
                )
        );

        RegistrationResponse expectedResponse = new RegistrationResponse(
                userId,
                verificationId,
                "+91******3210",
                300,
                AccountStatus.PENDING_VERIFICATION
        );

        when(registrationService.register(request))
                .thenReturn(expectedResponse);

        ResponseEntity<RegistrationResponse> response =
                userController.registerUser(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(userId, response.getBody().userId());
        assertEquals(verificationId, response.getBody().verificationId());

        verify(registrationService).register(request);
    }


    @Test
    void verifyPhone_shouldReturnOk_whenOtpIsValid() {

        VerifyPhoneRequest request =
                new VerifyPhoneRequest(verificationId, "123456");

        when(phoneVerificationService.verifyPhone(
                verificationId, "123456"
        )).thenReturn(true);

        ResponseEntity<PhoneVerificationResponse> response =
                userController.verifyPhone(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(AccountStatus.ACTIVE, response.getBody().accountStatus());

        verify(phoneVerificationService)
                .verifyPhone(verificationId, "123456");
    }

    @Test
    void verifyPhone_shouldReturnBadRequest_whenOtpIsInvalid() {

        VerifyPhoneRequest request =
                new VerifyPhoneRequest(verificationId, "123456");

        when(phoneVerificationService.verifyPhone(
                verificationId, "123456"
        )).thenReturn(false);

        ResponseEntity<PhoneVerificationResponse> response =
                userController.verifyPhone(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                AccountStatus.PENDING_VERIFICATION,
                response.getBody().accountStatus()
        );

        verify(phoneVerificationService)
                .verifyPhone(verificationId, "123456");
    }

    @Test
    void resendOtp_shouldReturnOk_whenRequestIsValid() {

        ResendOtpRequest request =
                new ResendOtpRequest(verificationId);

        UUID newVerificationId = UUID.randomUUID();

        ResendOtpResponse expectedResponse =
                new ResendOtpResponse(
                        "A new verification code has been sent",
                        newVerificationId,
                        "+91******3210",
                        300
                );

        when(otpResendService.resendOtp(verificationId))
                .thenReturn(expectedResponse);

        ResponseEntity<ResendOtpResponse> response =
                userController.resendOtp(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                newVerificationId,
                response.getBody().verificationId()
        );

        verify(otpResendService).resendOtp(verificationId);
    }

    @Test
    void registerUser_shouldReturnResponseBody_whenRegistrationSucceeds() {

        RegisterUserRequest request = new RegisterUserRequest(
                "Arpit Srivastava",
                "9876543210",
                "arpit@example.com",
                Set.of(
                        InitialAccountType.HOME_SEEKER,
                        InitialAccountType.PROPERTY_OWNER
                )
        );

        RegistrationResponse expectedResponse =
                new RegistrationResponse(
                        userId,
                        verificationId,
                        "+91******3210",
                        300,
                        AccountStatus.PENDING_VERIFICATION
                );

        when(registrationService.register(request))
                .thenReturn(expectedResponse);

        ResponseEntity<RegistrationResponse> response =
                userController.registerUser(request);

        assertNotNull(response.getBody());
        assertEquals(expectedResponse, response.getBody());
    }

    @Test
    void verifyPhone_shouldReturnExpectedMessage_whenOtpIsValid() {

        VerifyPhoneRequest request =
                new VerifyPhoneRequest(verificationId, "123456");

        when(phoneVerificationService.verifyPhone(
                verificationId, "123456"
        )).thenReturn(true);

        ResponseEntity<PhoneVerificationResponse> response =
                userController.verifyPhone(request);

        assertEquals(
                "Phone number verified successfully",
                response.getBody().message()
        );
    }

    @Test
    void verifyPhone_shouldReturnExpectedMessage_whenOtpIsInvalid() {

        VerifyPhoneRequest request =
                new VerifyPhoneRequest(verificationId, "123456");

        when(phoneVerificationService.verifyPhone(
                verificationId, "123456"
        )).thenReturn(false);

        ResponseEntity<PhoneVerificationResponse> response =
                userController.verifyPhone(request);

        assertEquals(
                "Invalid or expired verification code",
                response.getBody().message()
        );
    }

    @Test
    void resendOtp_shouldReturnExpectedMessage_whenRequestIsValid() {

        ResendOtpRequest request =
                new ResendOtpRequest(verificationId);

        ResendOtpResponse expectedResponse =
                new ResendOtpResponse(
                        "A new verification code has been sent",
                        UUID.randomUUID(),
                        "+91******3210",
                        300
                );

        when(otpResendService.resendOtp(verificationId))
                .thenReturn(expectedResponse);

        ResponseEntity<ResendOtpResponse> response =
                userController.resendOtp(request);

        assertEquals(
                "A new verification code has been sent",
                response.getBody().message()
        );
    }

    @Test
    void resendOtp_shouldPassCorrectVerificationId_toService() {

        ResendOtpRequest request =
                new ResendOtpRequest(verificationId);

        ResendOtpResponse expectedResponse =
                new ResendOtpResponse(
                        "A new verification code has been sent",
                        UUID.randomUUID(),
                        "+91******3210",
                        300
                );

        when(otpResendService.resendOtp(verificationId))
                .thenReturn(expectedResponse);

        userController.resendOtp(request);

        verify(otpResendService, times(1))
                .resendOtp(verificationId);
    }

}