
package com.dillidera.verification.service;

import com.dillidera.verification.delivery.OtpChannel;
import com.dillidera.verification.delivery.OtpDeliveryService;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OtpIssuanceService {

    private final OtpPreparationService otpPreparationService;
    private final OtpDeliveryService otpDeliveryService;

    public OtpIssuanceService(
            OtpPreparationService otpPreparationService,
            OtpDeliveryService otpDeliveryService
    ) {
        this.otpPreparationService = otpPreparationService;
        this.otpDeliveryService = otpDeliveryService;
    }

    public UUID issueOtp(
            UUID userId,
            OtpChannel channel,
            String destination,
            String purpose
    ) {
        GeneratedOtp generatedOtp = otpPreparationService.prepareOtp(
                userId,
                channel,
                purpose
        );

        try {
            otpDeliveryService.deliverOtp(
                    channel,
                    destination,
                    generatedOtp.rawOtp(),
                    purpose
            );
        } catch (RuntimeException deliveryException) {

            try {
                otpPreparationService.invalidateOtp(
                        generatedOtp.otpId()
                );
            } catch (RuntimeException invalidationException) {
                deliveryException.addSuppressed(invalidationException);
            }

            throw deliveryException;
        }

        return generatedOtp.otpId();
    }
}
