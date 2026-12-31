package com.dillidera.verification.service;

import com.dillidera.verification.delivery.OtpChannel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OtpPreparationService {

    private final OtpRateLimitService otpRateLimitService;
    private final OtpService otpService;

    public OtpPreparationService(
            OtpRateLimitService otpRateLimitService,
            OtpService otpService
    ) {
        this.otpRateLimitService = otpRateLimitService;
        this.otpService = otpService;
    }

    @Transactional
    public GeneratedOtp prepareOtp(
            UUID userId,
            OtpChannel channel,
            String purpose
    ) {
        otpRateLimitService.checkAndRecord(
                userId,
                channel,
                purpose
        );

        return otpService.generateOtp(userId, purpose);
    }

    @Transactional
    public void invalidateOtp(UUID otpId) {
        otpService.invalidateOtp(otpId);
    }
}