package com.dillidera.verification.delivery;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OtpDeliveryServiceTest {

    private OtpDeliveryProvider smsProvider;
    private OtpDeliveryService deliveryService;

    @BeforeEach
    void setUp() {
        smsProvider = mock(OtpDeliveryProvider.class);

        when(smsProvider.getChannel()).thenReturn(OtpChannel.SMS);

        deliveryService = new OtpDeliveryService(
                List.of(smsProvider)
        );
    }

    @Test
    void shouldDeliverOtpThroughCorrectProvider() {

        deliveryService.deliverOtp(
                OtpChannel.SMS,
                "+919876543210",
                "123456",
                "ACCOUNT_VERIFICATION"
        );

        verify(smsProvider).sendOtp(
                "+919876543210",
                "123456",
                "ACCOUNT_VERIFICATION"
        );
    }

    @Test
    void shouldThrowExceptionWhenProviderIsMissing() {

        assertThrows(
                IllegalStateException.class,
                () -> deliveryService.deliverOtp(
                        OtpChannel.EMAIL,
                        "user@example.com",
                        "123456",
                        "ACCOUNT_VERIFICATION"
                )
        );

        verify(smsProvider, never()).sendOtp(
                anyString(),
                anyString(),
                anyString()
        );
    }

    @Test
    void shouldRejectDuplicateProvidersForSameChannel() {

        OtpDeliveryProvider anotherSmsProvider =
                mock(OtpDeliveryProvider.class);

        when(anotherSmsProvider.getChannel())
                .thenReturn(OtpChannel.SMS);

        assertThrows(
                IllegalStateException.class,
                () -> new OtpDeliveryService(
                        List.of(smsProvider, anotherSmsProvider)
                )
        );
    }
}