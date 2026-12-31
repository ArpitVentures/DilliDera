package com.dillidera.identity.service;

import com.dillidera.identity.dto.ResendOtpResponse;
import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.entity.User;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.verification.delivery.OtpChannel;
import com.dillidera.verification.entity.VerificationOtp;
import com.dillidera.verification.repository.VerificationOtpRepository;
import com.dillidera.verification.service.OtpIssuanceService;
import com.dillidera.verification.service.OtpPurpose;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpResendServiceTest {

    @Mock
    private VerificationOtpRepository otpRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OtpIssuanceService otpIssuanceService;

    @InjectMocks
    private OtpResendService otpResendService;

    private UUID verificationId;
    private UUID userId;
    private UUID newVerificationId;
    private User user;
    private VerificationOtp verificationOtp;

    @BeforeEach
    void setUp() {
        verificationId = UUID.randomUUID();
        userId = UUID.randomUUID();
        newVerificationId = UUID.randomUUID();

        user = mock(User.class);
        verificationOtp = mock(VerificationOtp.class);
    }

    @Test
    void resendOtp_shouldReturnNewVerificationId_whenRequestIsValid() {

        when(verificationOtp.getUserId()).thenReturn(userId);

        when(verificationOtp.getPurpose())
                .thenReturn(OtpPurpose.PHONE_VERIFICATION);

        when(user.getId()).thenReturn(userId);

        when(user.getAccountStatus())
                .thenReturn(AccountStatus.PENDING_VERIFICATION);

        when(user.getPhoneNumber())
                .thenReturn("+919876543210");

        when(otpRepository.findById(verificationId))
                .thenReturn(Optional.of(verificationOtp));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(otpIssuanceService.issueOtp(
                userId,
                OtpChannel.SMS,
                "+919876543210",
                OtpPurpose.PHONE_VERIFICATION
        )).thenReturn(newVerificationId);

        ResendOtpResponse response =
                otpResendService.resendOtp(verificationId);

        assertNotNull(response);
        assertEquals(
                "A new verification code has been sent",
                response.message()
        );
        assertEquals(newVerificationId, response.verificationId());
        assertEquals("+91******3210", response.phoneNumber());
        assertEquals(300, response.expiresInSeconds());

        verify(otpIssuanceService).issueOtp(
                userId,
                OtpChannel.SMS,
                "+919876543210",
                OtpPurpose.PHONE_VERIFICATION
        );
    }

    @Test
    void resendOtp_shouldThrowException_whenVerificationIdDoesNotExist() {

        when(otpRepository.findById(verificationId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> otpResendService.resendOtp(verificationId)
        );

        assertEquals(
                "Invalid verification request",
                exception.getMessage()
        );

        verify(otpRepository).findById(verificationId);

        verifyNoInteractions(
                userRepository,
                otpIssuanceService
        );
    }

    @Test
    void resendOtp_shouldThrowException_whenPurposeIsIncorrect() {

        when(otpRepository.findById(verificationId))
                .thenReturn(Optional.of(verificationOtp));

        when(verificationOtp.getPurpose())
                .thenReturn("EMAIL_VERIFICATION");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> otpResendService.resendOtp(verificationId)
        );

        assertEquals(
                "Invalid verification request",
                exception.getMessage()
        );

        verifyNoInteractions(userRepository, otpIssuanceService);
    }

    @Test
    void resendOtp_shouldThrowException_whenUserDoesNotExist() {

        when(otpRepository.findById(verificationId))
                .thenReturn(Optional.of(verificationOtp));

        when(verificationOtp.getPurpose())
                .thenReturn(OtpPurpose.PHONE_VERIFICATION);

        when(verificationOtp.getUserId())
                .thenReturn(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> otpResendService.resendOtp(verificationId)
        );

        assertEquals(
                "Invalid verification request",
                exception.getMessage()
        );

        verify(userRepository).findById(userId);
        verifyNoInteractions(otpIssuanceService);
    }

    @Test
    void resendOtp_shouldThrowException_whenAccountIsAlreadyActive() {

        when(otpRepository.findById(verificationId))
                .thenReturn(Optional.of(verificationOtp));

        when(verificationOtp.getPurpose())
                .thenReturn(OtpPurpose.PHONE_VERIFICATION);

        when(verificationOtp.getUserId())
                .thenReturn(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(user.getAccountStatus())
                .thenReturn(AccountStatus.ACTIVE);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> otpResendService.resendOtp(verificationId)
        );

        assertEquals(
                "Account does not require phone verification",
                exception.getMessage()
        );

        verifyNoInteractions(otpIssuanceService);
    }

    @Test
    void resendOtp_shouldThrowException_whenVerificationIdIsNull() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> otpResendService.resendOtp(null)
        );

        assertEquals(
                "Verification ID is required",
                exception.getMessage()
        );

        verifyNoInteractions(
                otpRepository,
                userRepository,
                otpIssuanceService
        );
    }

    @Test
    void resendOtp_shouldThrowException_whenAccountIsSuspended() {

        when(otpRepository.findById(verificationId))
                .thenReturn(Optional.of(verificationOtp));

        when(verificationOtp.getPurpose())
                .thenReturn(OtpPurpose.PHONE_VERIFICATION);

        when(verificationOtp.getUserId())
                .thenReturn(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(user.getAccountStatus())
                .thenReturn(AccountStatus.SUSPENDED);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> otpResendService.resendOtp(verificationId)
        );

        assertEquals(
                "Account does not require phone verification",
                exception.getMessage()
        );

        verifyNoInteractions(otpIssuanceService);
    }
}