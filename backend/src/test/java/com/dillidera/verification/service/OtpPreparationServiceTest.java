package com.dillidera.verification.service;

import com.dillidera.common.exception.OtpRateLimitExceededException;
import com.dillidera.verification.delivery.OtpChannel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpPreparationServiceTest {

    @Mock
    private OtpRateLimitService otpRateLimitService;

    @Mock
    private OtpService otpService;

    private OtpPreparationService otpPreparationService;

    private UUID userId;
    private UUID otpId;

    private static final String PURPOSE = "ACCOUNT_VERIFICATION";
    private static final String OTP = "123456";

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        otpId = UUID.randomUUID();

        otpPreparationService = new OtpPreparationService(
                otpRateLimitService,
                otpService
        );
    }

    @Test
    void shouldCheckRateLimitBeforeGeneratingOtp() {

        GeneratedOtp generatedOtp = new GeneratedOtp(otpId, OTP);

        when(otpService.generateOtp(userId, PURPOSE))
                .thenReturn(generatedOtp);

        GeneratedOtp result = otpPreparationService.prepareOtp(
                userId,
                OtpChannel.SMS,
                PURPOSE
        );

        assertEquals(generatedOtp, result);

        var inOrder = inOrder(otpRateLimitService, otpService);

        inOrder.verify(otpRateLimitService)
                .checkAndRecord(userId, OtpChannel.SMS, PURPOSE);

        inOrder.verify(otpService)
                .generateOtp(userId, PURPOSE);
    }

    @Test
    void shouldNotGenerateOtpWhenRateLimitExceeded() {

        doThrow(new OtpRateLimitExceededException(
                "Too many OTP requests",
                120
        )).when(otpRateLimitService)
                .checkAndRecord(userId, OtpChannel.SMS, PURPOSE);

        assertThrows(
                OtpRateLimitExceededException.class,
                () -> otpPreparationService.prepareOtp(
                        userId,
                        OtpChannel.SMS,
                        PURPOSE
                )
        );

        verifyNoInteractions(otpService);
    }

    @Test
    void shouldDelegateOtpInvalidation() {

        otpPreparationService.invalidateOtp(otpId);

        verify(otpService).invalidateOtp(otpId);
    }
}
