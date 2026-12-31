package com.dillidera.auth.service;

import com.dillidera.auth.dto.AuthTokenResponse;
import com.dillidera.auth.dto.LoginOtpRequest;
import com.dillidera.auth.dto.LoginOtpResponse;
import com.dillidera.auth.dto.VerifyLoginOtpRequest;
import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.entity.User;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.identity.repository.UserRoleRepository;
import com.dillidera.verification.delivery.OtpChannel;
import com.dillidera.verification.service.OtpIssuanceService;
import com.dillidera.verification.service.OtpPurpose;
import com.dillidera.verification.service.OtpService;
import com.dillidera.verification.entity.VerificationOtp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthenticationService {

    private static final long OTP_EXPIRY_SECONDS = 300;

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final OtpIssuanceService otpIssuanceService;
    private final OtpService otpService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final long accessTokenExpirySeconds;

    public AuthenticationService(
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            OtpIssuanceService otpIssuanceService,
            OtpService otpService,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            @Value("${dillidera.jwt.access-token-expiry-seconds}")
            long accessTokenExpirySeconds
    ) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.otpIssuanceService = otpIssuanceService;
        this.otpService = otpService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.accessTokenExpirySeconds = accessTokenExpirySeconds;
    }

    public LoginOtpResponse requestLoginOtp(LoginOtpRequest request) {

        String phoneNumber = "+91" + request.phoneNumber();

        User user = userRepository.findByPhoneNumber(phoneNumber)
                .orElse(null);

        if (user == null ||
                user.getAccountStatus() != AccountStatus.ACTIVE ||
                user.getPhoneVerifiedAt() == null) {

            return new LoginOtpResponse(
                    "If an eligible account exists, a verification code will be sent.",
                    maskPhoneNumber(phoneNumber),
                    OTP_EXPIRY_SECONDS
            );
        }

        otpIssuanceService.issueOtp(
                user.getId(),
                OtpChannel.SMS,
                user.getPhoneNumber(),
                OtpPurpose.LOGIN
        );

        return new LoginOtpResponse(
                "If an eligible account exists, a verification code will be sent.",
                maskPhoneNumber(phoneNumber),
                OTP_EXPIRY_SECONDS
        );
    }

    @Transactional
    public AuthTokenResponse verifyLoginOtp(VerifyLoginOtpRequest request) {

        if (request == null ||
                request.verificationId() == null ||
                request.otp() == null ||
                !request.otp().matches("^\\d{6}$")) {
            return null;
        }

        VerificationOtp otp =
                otpService.getOtpById(request.verificationId());

        if (otp == null ||
                !OtpPurpose.LOGIN.equals(otp.getPurpose())) {
            return null;
        }

        User user = userRepository.findById(otp.getUserId())
                .orElse(null);

        if (user == null ||
                user.getAccountStatus() != AccountStatus.ACTIVE ||
                user.getPhoneVerifiedAt() == null) {
            return null;
        }

        boolean verified = otpService.verifyOtp(
                request.verificationId(),
                user.getId(),
                OtpPurpose.LOGIN,
                request.otp()
        );

        if (!verified) {
            return null;
        }

        Set<String> roles = userRoleRepository
                .findByUser_Id(user.getId())
                .stream()
                .map(userRole -> userRole.getRole().getRoleName())
                .collect(Collectors.toUnmodifiableSet());

        String accessToken = jwtService.generateAccessToken(
                user.getId(),
                roles
        );

        String refreshToken =
                refreshTokenService.issueRefreshToken(user);

        return new AuthTokenResponse(
                accessToken,
                refreshToken,
                "Bearer",
                accessTokenExpirySeconds,
                roles
        );
    }

    private String maskPhoneNumber(String phoneNumber) {

        if (phoneNumber == null || phoneNumber.length() < 4) {
            return "********";
        }

        return "+91******" +
                phoneNumber.substring(phoneNumber.length() - 4);
    }
}
