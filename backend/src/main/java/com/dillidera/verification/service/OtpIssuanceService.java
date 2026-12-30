package com.dillidera.verification.service;

import com.dillidera.verification.delivery.OtpChannel;
import com.dillidera.verification.delivery.OtpDeliveryService;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OtpIssuanceService {

    private final OtpService otpService;
    private final OtpDeliveryService otpDeliveryService;

    public OtpIssuanceService(
            OtpService otpService,
            OtpDeliveryService otpDeliveryService
    ) {
        this.otpService = otpService;
        this.otpDeliveryService = otpDeliveryService;
    }

    public UUID issueOtp(
            UUID userId,
            OtpChannel channel,
            String destination,
            String purpose
    ) {
        GeneratedOtp generatedOtp = otpService.generateOtp(userId, purpose);

        try {
            otpDeliveryService.deliverOtp(
                    channel,
                    destination,
                    generatedOtp.rawOtp(),
                    purpose
            );
        } catch (RuntimeException deliveryException) {

            try {
                otpService.invalidateOtp(generatedOtp.otpId());
            } catch (RuntimeException invalidationException) {
                deliveryException.addSuppressed(invalidationException);
            }

            throw deliveryException;
        }

        return generatedOtp.otpId();
    }
}