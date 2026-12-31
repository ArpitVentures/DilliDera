package com.dillidera.identity.service;

import com.dillidera.identity.dto.RegisterUserRequest;
import com.dillidera.identity.dto.RegistrationResponse;
import com.dillidera.identity.dto.UserResponse;
import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.verification.delivery.OtpChannel;
import com.dillidera.verification.service.OtpIssuanceService;
import com.dillidera.verification.service.OtpPurpose;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private static final long OTP_EXPIRY_SECONDS = 300;

    private final UserService userService;
    private final OtpIssuanceService otpIssuanceService;

    public RegistrationService(
            UserService userService,
            OtpIssuanceService otpIssuanceService
    ) {
        this.userService = userService;
        this.otpIssuanceService = otpIssuanceService;
    }

    @Transactional
    public RegistrationResponse register(RegisterUserRequest request) {

        UserResponse user = userService.registerUser(request);

        var verificationId = otpIssuanceService.issueOtp(
                user.id(),
                OtpChannel.SMS,
                user.phoneNumber(),
                OtpPurpose.PHONE_VERIFICATION
        );

        return new RegistrationResponse(
                user.id(),
                verificationId,
                maskPhoneNumber(user.phoneNumber()),
                OTP_EXPIRY_SECONDS,
                AccountStatus.PENDING_VERIFICATION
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
