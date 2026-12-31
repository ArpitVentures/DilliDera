package com.dillidera.verification.service;

import com.dillidera.verification.entity.VerificationOtp;
import com.dillidera.verification.generator.OtpGenerator;
import com.dillidera.verification.repository.VerificationOtpRepository;

import com.dillidera.common.exception.OtpRateLimitExceededException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpServiceTest {

    private static final String PURPOSE = "ACCOUNT_VERIFICATION";

    @Mock
    private VerificationOtpRepository otpRepository;

    @Mock
    private OtpGenerator otpGenerator;

    private OtpService otpService;

    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        otpService = new OtpService(
                otpRepository,
                otpGenerator,
                "test-secret-for-unit-tests-only"
        );
    }

    private VerificationOtp generateAndCaptureOtp(
            UUID otpId,
            String rawOtp
    ) {
        when(otpGenerator.generateOtp()).thenReturn(rawOtp);

        when(otpRepository
                .findTopByUserIdAndPurposeAndConsumedAtIsNullAndInvalidatedAtIsNullOrderByCreatedAtDesc(
                        userId,
                        PURPOSE
                ))
                .thenReturn(Optional.empty());

        when(otpRepository.save(any(VerificationOtp.class)))
                .thenAnswer(invocation -> {
                    VerificationOtp otp = invocation.getArgument(0);
                    ReflectionTestUtils.setField(otp, "id", otpId);
                    return otp;
                });

        GeneratedOtp generatedOtp = otpService.generateOtp(
                userId,
                PURPOSE
        );

        assertEquals(otpId, generatedOtp.otpId());
        assertEquals(rawOtp, generatedOtp.rawOtp());

        ArgumentCaptor<VerificationOtp> captor =
                ArgumentCaptor.forClass(VerificationOtp.class);

        verify(otpRepository).save(captor.capture());

        return captor.getValue();
    }

    @Test
    void shouldGenerateAndStoreOtpHash() {

        UUID otpId = UUID.randomUUID();

        VerificationOtp otp = generateAndCaptureOtp(
                otpId,
                "123456"
        );

        assertNotNull(otp.getOtpHash());
        assertNotEquals("123456", otp.getOtpHash());

        assertEquals(userId, otp.getUserId());
        assertEquals(PURPOSE, otp.getPurpose());

        assertTrue(otp.getExpiresAt().isAfter(Instant.now()));

        assertEquals(0, otp.getAttempts());
        assertEquals(5, otp.getMaxAttempts());
    }

    @Test
    void shouldRejectInvalidOtpFormat() {
        boolean result = otpService.verifyOtp(
                UUID.randomUUID(),
                userId,
                PURPOSE,
                "12AB56"
        );

        assertFalse(result);

        verifyNoInteractions(otpRepository);
    }

    @Test
    void shouldVerifyCorrectOtpSuccessfully() {
        UUID otpId = UUID.randomUUID();
        String rawOtp = "123456";
        VerificationOtp otpEntity = generateAndCaptureOtp(otpId, rawOtp);

        when(otpRepository.findByIdForUpdate(otpId))
                .thenReturn(Optional.of(otpEntity));

        boolean result = otpService.verifyOtp(
                otpId,
                userId,
                PURPOSE,
                rawOtp
        );

        assertTrue(result);
        assertNotNull(otpEntity.getConsumedAt());
        assertEquals(1, otpEntity.getAttempts());
    }

    @Test
    void shouldRejectWrongOtpAndIncrementAttempts() {
        UUID otpId = UUID.randomUUID();
        VerificationOtp otp = generateAndCaptureOtp(otpId, "123456");

        when(otpRepository.findByIdForUpdate(otpId))
                .thenReturn(Optional.of(otp));

        boolean result = otpService.verifyOtp(
                otpId,
                userId,
                PURPOSE,
                "654321"
        );

        assertFalse(result);
        assertEquals(1, otp.getAttempts());
        assertNull(otp.getConsumedAt());
    }

    @Test
    void shouldRejectOtpAfterMaximumFailedAttempts() {
        UUID otpId = UUID.randomUUID();
        VerificationOtp otp = generateAndCaptureOtp(otpId, "123456");

        when(otpRepository.findByIdForUpdate(otpId))
                .thenReturn(Optional.of(otp));

        for (int i = 0; i < 5; i++) {
            boolean result = otpService.verifyOtp(
                    otpId, userId, PURPOSE, "654321"
            );

            assertFalse(result);
        }

        assertEquals(5, otp.getAttempts());

        boolean sixthAttempt = otpService.verifyOtp(
                otpId, userId, PURPOSE, "123456"
        );

        assertFalse(sixthAttempt);
        assertEquals(5, otp.getAttempts());
    }

    @Test
    void shouldRejectExpiredOtp() {
        UUID otpId = UUID.randomUUID();
        VerificationOtp otp = generateAndCaptureOtp(otpId, "123456");
        otp.setExpiresAt(Instant.now().minusSeconds(60));

        when(otpRepository.findByIdForUpdate(otpId))
                .thenReturn(Optional.of(otp));

        boolean result = otpService.verifyOtp(
                otpId, userId, PURPOSE, "123456"
        );

        assertFalse(result);
        assertEquals(0, otp.getAttempts());
        assertNull(otp.getConsumedAt());
    }

    @Test
    void shouldRejectAlreadyConsumedOtp() {
        UUID otpId = UUID.randomUUID();
        VerificationOtp otp = generateAndCaptureOtp(otpId, "123456");

        when(otpRepository.findByIdForUpdate(otpId))
                .thenReturn(Optional.of(otp));

        assertTrue(otpService.verifyOtp(
                otpId, userId, PURPOSE, "123456"
        ));

        assertFalse(otpService.verifyOtp(
                otpId, userId, PURPOSE, "123456"
        ));

        assertNotNull(otp.getConsumedAt());
    }

    @Test
    void shouldRejectOtpBelongingToAnotherUser() {
        UUID otpId = UUID.randomUUID();
        UUID anotherUserId = UUID.randomUUID();
        VerificationOtp otp = generateAndCaptureOtp(otpId, "123456");

        when(otpRepository.findByIdForUpdate(otpId))
                .thenReturn(Optional.of(otp));

        boolean result = otpService.verifyOtp(
                otpId,
                anotherUserId,
                PURPOSE,
                "123456"
        );

        assertFalse(result);
        assertNull(otp.getConsumedAt());
        assertEquals(0, otp.getAttempts());
    }

    @Test
    void shouldEnforceResendCooldown() {
        VerificationOtp recentOtp = mock(VerificationOtp.class);
        when(recentOtp.getCreatedAt()).thenReturn(Instant.now().minusSeconds(20));

        when(otpRepository
                .findTopByUserIdAndPurposeAndConsumedAtIsNullAndInvalidatedAtIsNullOrderByCreatedAtDesc(
                        userId,
                        PURPOSE
                ))
                .thenReturn(Optional.of(recentOtp));

        OtpRateLimitExceededException exception = assertThrows(
                OtpRateLimitExceededException.class,
                () -> otpService.generateOtp(userId, PURPOSE)
        );

        assertTrue(exception.getRetryAfterSeconds() > 0);

        verifyNoInteractions(otpGenerator);
        verify(otpRepository, never()).save(any());
    }

    @Test
    void shouldRejectInvalidatedOtp() {

        UUID otpId = UUID.randomUUID();

        VerificationOtp otp = generateAndCaptureOtp(
                otpId,
                "123456"
        );

        otp.setInvalidatedAt(Instant.now());

        when(otpRepository.findByIdForUpdate(otpId))
                .thenReturn(Optional.of(otp));

        boolean result = otpService.verifyOtp(
                otpId,
                userId,
                PURPOSE,
                "123456"
        );

        assertFalse(result);
        assertNotNull(otp.getInvalidatedAt());
        assertEquals(0, otp.getAttempts());
        assertNull(otp.getConsumedAt());
    }

    @Test
    void shouldInvalidateOtpSuccessfully() {

        UUID otpId = UUID.randomUUID();

        when(otpRepository.invalidateOtp(
                eq(otpId),
                any(Instant.class)
        )).thenReturn(1);

        boolean result = otpService.invalidateOtp(otpId);

        assertTrue(result);

        verify(otpRepository).invalidateOtp(
                eq(otpId),
                any(Instant.class)
        );
    }

    @Test
    void shouldReturnFalseWhenOtpCannotBeInvalidated() {

        UUID otpId = UUID.randomUUID();

        when(otpRepository.invalidateOtp(
                eq(otpId),
                any(Instant.class)
        )).thenReturn(0);

        boolean result = otpService.invalidateOtp(otpId);

        assertFalse(result);
    }

    @Test
    void shouldRejectNullOtpIdDuringInvalidation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> otpService.invalidateOtp(null)
        );

        verifyNoInteractions(otpRepository);
    }
}