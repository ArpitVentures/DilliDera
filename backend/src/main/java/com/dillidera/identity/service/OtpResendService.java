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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OtpResendService {

    private static final long OTP_EXPIRY_SECONDS = 300;

    private final VerificationOtpRepository otpRepository;
    private final UserRepository userRepository;
    private final OtpIssuanceService otpIssuanceService;

    public OtpResendService(
            VerificationOtpRepository otpRepository,
            UserRepository userRepository,
            OtpIssuanceService otpIssuanceService
    ) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.otpIssuanceService = otpIssuanceService;
    }

    @Transactional
    public ResendOtpResponse resendOtp(UUID verificationId) {

        if (verificationId == null) {
            throw new IllegalArgumentException(
                    "Verification ID is required"
            );
        }

        VerificationOtp existingOtp = otpRepository
                .findById(verificationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid verification request"
                ));

        if (!OtpPurpose.PHONE_VERIFICATION.equals(
                existingOtp.getPurpose()
        )) {
            throw new IllegalArgumentException(
                    "Invalid verification request"
            );
        }

        User user = userRepository
                .findById(existingOtp.getUserId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid verification request"
                ));

        if (user.getAccountStatus() !=
                AccountStatus.PENDING_VERIFICATION) {
            throw new IllegalStateException(
                    "Account does not require phone verification"
            );
        }

        UUID newVerificationId = otpIssuanceService.issueOtp(
                user.getId(),
                OtpChannel.SMS,
                user.getPhoneNumber(),
                OtpPurpose.PHONE_VERIFICATION
        );

        return new ResendOtpResponse(
                "A new verification code has been sent",
                newVerificationId,
                maskPhoneNumber(user.getPhoneNumber()),
                OTP_EXPIRY_SECONDS
        );
    }

    private String maskPhoneNumber(String phoneNumber) {

        if (phoneNumber == null || phoneNumber.length() < 4) {
            throw new IllegalArgumentException(
                    "Invalid phone number"
            );
        }

        return "+91******" +
                phoneNumber.substring(phoneNumber.length() - 4);
    }
}
