package com.dillidera.identity.service;

import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.entity.User;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.verification.entity.VerificationOtp;
import com.dillidera.verification.repository.VerificationOtpRepository;
import com.dillidera.verification.service.OtpPurpose;
import com.dillidera.verification.service.OtpService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhoneVerificationServiceTest {

    @Mock
    private VerificationOtpRepository otpRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OtpService otpService;

    private PhoneVerificationService phoneVerificationService;

    private UUID userId;
    private UUID verificationId;

    private User user;
    private VerificationOtp verificationOtp;

    @BeforeEach
    void setUp() {

        phoneVerificationService = new PhoneVerificationService(
                otpRepository,
                userRepository,
                otpService
        );

        userId = UUID.randomUUID();
        verificationId = UUID.randomUUID();

        user = new User(
                "Test User",
                "test@example.com",
                "+919876543210"
        );

        ReflectionTestUtils.setField(user, "id", userId);
        ReflectionTestUtils.setField(
                user,
                "accountStatus",
                AccountStatus.PENDING_VERIFICATION
        );

        verificationOtp = VerificationOtp.create();
        verificationOtp.setUserId(userId);
        verificationOtp.setPurpose(
                OtpPurpose.PHONE_VERIFICATION
        );
    }

    private void mockVerificationLookup() {

        when(otpRepository.findById(verificationId))
                .thenReturn(Optional.of(verificationOtp));

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));
    }

    @Test
    void shouldActivateAccountAfterSuccessfulVerification() {

        mockVerificationLookup();

        when(otpService.verifyOtp(
                verificationId,
                userId,
                OtpPurpose.PHONE_VERIFICATION,
                "123456"
        )).thenReturn(true);

        boolean result = phoneVerificationService.verifyPhone(
                verificationId,
                "123456"
        );

        assertTrue(result);
        assertEquals(AccountStatus.ACTIVE, user.getAccountStatus());
        assertNotNull(user.getPhoneVerifiedAt());
    }

    @Test
    void shouldNotActivateAccountWhenOtpIsIncorrect() {

        mockVerificationLookup();

        when(otpService.verifyOtp(
                verificationId,
                userId,
                OtpPurpose.PHONE_VERIFICATION,
                "654321"
        )).thenReturn(false);

        boolean result = phoneVerificationService.verifyPhone(
                verificationId,
                "654321"
        );

        assertFalse(result);

        assertEquals(
                AccountStatus.PENDING_VERIFICATION,
                user.getAccountStatus()
        );

        assertNull(user.getPhoneVerifiedAt());
    }

    @Test
    void shouldRejectUnknownVerificationId() {

        when(otpRepository.findById(verificationId))
                .thenReturn(Optional.empty());

        boolean result = phoneVerificationService.verifyPhone(
                verificationId,
                "123456"
        );

        assertFalse(result);

        verifyNoInteractions(userRepository, otpService);
    }

    @Test
    void shouldRejectOtpWithWrongPurpose() {

        verificationOtp.setPurpose("PASSWORD_RESET");

        when(otpRepository.findById(verificationId))
                .thenReturn(Optional.of(verificationOtp));

        boolean result = phoneVerificationService.verifyPhone(
                verificationId,
                "123456"
        );

        assertFalse(result);

        verifyNoInteractions(userRepository, otpService);
    }

    @Test
    void shouldNotActivateAccountWhenUserDoesNotExist() {

        when(otpRepository.findById(verificationId))
                .thenReturn(Optional.of(verificationOtp));

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        boolean result = phoneVerificationService.verifyPhone(
                verificationId,
                "123456"
        );

        assertFalse(result);

        verifyNoInteractions(otpService);
    }

    @Test
    void shouldNotReactivateSuspendedAccount() {

        ReflectionTestUtils.setField(
                user,
                "accountStatus",
                AccountStatus.SUSPENDED
        );

        mockVerificationLookup();

        boolean result = phoneVerificationService.verifyPhone(
                verificationId,
                "123456"
        );

        assertFalse(result);

        assertEquals(
                AccountStatus.SUSPENDED,
                user.getAccountStatus()
        );

        verifyNoInteractions(otpService);
    }

    @Test
    void shouldRejectNullVerificationId() {

        boolean result = phoneVerificationService.verifyPhone(
                null,
                "123456"
        );

        assertFalse(result);

        verifyNoInteractions(
                otpRepository,
                userRepository,
                otpService
        );
    }
}
