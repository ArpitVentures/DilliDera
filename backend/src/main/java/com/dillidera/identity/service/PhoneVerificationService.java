package com.dillidera.identity.service;

import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.entity.User;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.verification.entity.VerificationOtp;
import com.dillidera.verification.repository.VerificationOtpRepository;
import com.dillidera.verification.service.OtpPurpose;
import com.dillidera.verification.service.OtpService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PhoneVerificationService {

    private final VerificationOtpRepository otpRepository;
    private final UserRepository userRepository;
    private final OtpService otpService;

    public PhoneVerificationService(
            VerificationOtpRepository otpRepository,
            UserRepository userRepository,
            OtpService otpService
    ) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.otpService = otpService;
    }

    @Transactional
    public boolean verifyPhone(UUID verificationId, String submittedOtp) {

        if (verificationId == null || submittedOtp == null) {
            return false;
        }

        VerificationOtp verificationOtp = otpRepository
                .findById(verificationId)
                .orElse(null);

        if (verificationOtp == null ||
                !OtpPurpose.PHONE_VERIFICATION.equals(
                        verificationOtp.getPurpose()
                )) {
            return false;
        }

        User user = userRepository
                .findById(verificationOtp.getUserId())
                .orElse(null);

        if (user == null ||
                user.getAccountStatus() != AccountStatus.PENDING_VERIFICATION) {
            return false;
        }

        boolean verified = otpService.verifyOtp(
                verificationId,
                user.getId(),
                OtpPurpose.PHONE_VERIFICATION,
                submittedOtp
        );

        if (!verified) {
            return false;
        }

        user.markPhoneVerified();

        return true;
    }
}