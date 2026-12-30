package com.dillidera.verification.service;

import com.dillidera.verification.delivery.OtpChannel;
import com.dillidera.verification.delivery.OtpDeliveryService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpIssuanceServiceTest {

    @Mock
    private OtpService otpService;

    @Mock
    private OtpDeliveryService otpDeliveryService;

    private OtpIssuanceService otpIssuanceService;

    private UUID userId;
    private UUID otpId;

    private static final String PURPOSE = "ACCOUNT_VERIFICATION";
    private static final String DESTINATION = "+919876543210";
    private static final String OTP = "123456";

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        otpId = UUID.randomUUID();

        otpIssuanceService = new OtpIssuanceService(
                otpService,
                otpDeliveryService
        );
    }

    @Test
    void shouldGenerateAndDeliverOtpSuccessfully() {

        when(otpService.generateOtp(userId, PURPOSE))
                .thenReturn(new GeneratedOtp(otpId, OTP));

        UUID issuedOtpId = otpIssuanceService.issueOtp(
                userId,
                OtpChannel.SMS,
                DESTINATION,
                PURPOSE
        );

        assertEquals(otpId, issuedOtpId);

        verify(otpService).generateOtp(userId, PURPOSE);

        verify(otpDeliveryService).deliverOtp(
                OtpChannel.SMS,
                DESTINATION,
                OTP,
                PURPOSE
        );
    }

    @Test
    void shouldNotDeliverOtpWhenGenerationFails() {

        when(otpService.generateOtp(userId, PURPOSE))
                .thenThrow(new IllegalStateException("OTP generation failed"));

        assertThrows(
                IllegalStateException.class,
                () -> otpIssuanceService.issueOtp(
                        userId,
                        OtpChannel.SMS,
                        DESTINATION,
                        PURPOSE
                )
        );

        verifyNoInteractions(otpDeliveryService);
    }

    @Test
    void shouldPropagateDeliveryFailure() {

        when(otpService.generateOtp(userId, PURPOSE))
                .thenReturn(new GeneratedOtp(otpId, OTP));

        doThrow(new IllegalStateException("Delivery failed"))
                .when(otpDeliveryService)
                .deliverOtp(
                        OtpChannel.SMS,
                        DESTINATION,
                        OTP,
                        PURPOSE
                );

        assertThrows(
                IllegalStateException.class,
                () -> otpIssuanceService.issueOtp(
                        userId,
                        OtpChannel.SMS,
                        DESTINATION,
                        PURPOSE
                )
        );

        verify(otpService).generateOtp(userId, PURPOSE);
        verify(otpService).invalidateOtp(otpId);
    }

    @Test
    void shouldPreserveDeliveryFailureWhenInvalidationFails() {

        when(otpService.generateOtp(userId, PURPOSE))
                .thenReturn(new GeneratedOtp(otpId, OTP));

        IllegalStateException deliveryException =
                new IllegalStateException("Delivery failed");

        IllegalStateException invalidationException =
                new IllegalStateException("Invalidation failed");

        doThrow(deliveryException)
                .when(otpDeliveryService)
                .deliverOtp(
                        OtpChannel.SMS,
                        DESTINATION,
                        OTP,
                        PURPOSE
                );

        doThrow(invalidationException)
                .when(otpService)
                .invalidateOtp(otpId);

        IllegalStateException thrownException = assertThrows(
                IllegalStateException.class,
                () -> otpIssuanceService.issueOtp(
                        userId,
                        OtpChannel.SMS,
                        DESTINATION,
                        PURPOSE
                )
        );

        assertSame(deliveryException, thrownException);

        assertEquals(
                1,
                thrownException.getSuppressed().length
        );

        assertSame(
                invalidationException,
                thrownException.getSuppressed()[0]
        );
    }
}