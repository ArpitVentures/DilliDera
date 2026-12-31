package com.dillidera.verification.service;

import com.dillidera.verification.entity.VerificationOtp;
import com.dillidera.verification.generator.OtpGenerator;
import com.dillidera.verification.repository.VerificationOtpRepository;
import com.dillidera.common.exception.OtpRateLimitExceededException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
public class OtpService {

    private static final Duration OTP_VALIDITY = Duration.ofMinutes(5);
    private static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60);
    private static final int MAX_ATTEMPTS = 5;
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final VerificationOtpRepository otpRepository;
    private final OtpGenerator otpGenerator;
    private final SecretKeySpec secretKey;

    public OtpService(
            VerificationOtpRepository otpRepository,
            OtpGenerator otpGenerator,
            @Value("${dillidera.otp.secret}") String otpSecret
    ) {
        if (otpSecret == null || otpSecret.isBlank()) {
            throw new IllegalArgumentException("OTP secret must be configured");
        }

        this.otpRepository = otpRepository;
        this.otpGenerator = otpGenerator;
        this.secretKey = new SecretKeySpec(
                otpSecret.getBytes(StandardCharsets.UTF_8),
                HMAC_ALGORITHM
        );
    }

    @Transactional(readOnly = true)
    public VerificationOtp getOtpById(UUID otpId) {
        if (otpId == null) {
            return null;
        }

        return otpRepository.findById(otpId).orElse(null);
    }

    @Transactional
    public GeneratedOtp generateOtp(UUID userId, String purpose) {

        if (userId == null || purpose == null || purpose.isBlank()) {
            throw new IllegalArgumentException("User ID and purpose are required");
        }

        Instant now = Instant.now();

        Optional<VerificationOtp> existingOtp = otpRepository
                .findTopByUserIdAndPurposeAndConsumedAtIsNullAndInvalidatedAtIsNullOrderByCreatedAtDesc(
                        userId,
                        purpose
                );

        if (existingOtp.isPresent()) {
            VerificationOtp previous = existingOtp.get();

            if (previous.getCreatedAt() != null) {

                Instant cooldownEndsAt =
                        previous.getCreatedAt().plus(RESEND_COOLDOWN);

                if (now.isBefore(cooldownEndsAt)) {

                    long retryAfterSeconds = Math.max(
                            1,
                            Duration.between(now, cooldownEndsAt).getSeconds()
                    );

                    throw new OtpRateLimitExceededException(
                            "Please wait before requesting another OTP",
                            retryAfterSeconds
                    );
                }
            }

            otpRepository.invalidateOtp(previous.getId(), now);
        }

        String rawOtp = otpGenerator.generateOtp();

        VerificationOtp otp = VerificationOtp.create();
        otp.setUserId(userId);
        otp.setPurpose(purpose);
        otp.setOtpHash(hashOtp(userId, purpose, rawOtp));
        otp.setExpiresAt(now.plus(OTP_VALIDITY));
        otp.setAttempts(0);
        otp.setMaxAttempts(MAX_ATTEMPTS);

        VerificationOtp savedOtp = otpRepository.save(otp);

        return new GeneratedOtp(
                savedOtp.getId(),
                rawOtp
        );
    }

    @Transactional
    public boolean verifyOtp(UUID otpId, UUID userId, String purpose, String submittedOtp) {

        if (otpId == null || userId == null ||
                purpose == null || submittedOtp == null ||
                !submittedOtp.matches("\\d{6}")) {
            return false;
        }

        VerificationOtp otp = otpRepository
                .findByIdForUpdate(otpId)
                .orElse(null);

        if (otp == null ||
                !otp.getUserId().equals(userId) ||
                !otp.getPurpose().equals(purpose) ||
                otp.getConsumedAt() != null ||
                otp.getInvalidatedAt() != null) {
            return false;
        }

        Instant now = Instant.now();

        if (!now.isBefore(otp.getExpiresAt()) ||
                otp.getAttempts() >= otp.getMaxAttempts()) {
            return false;
        }

        otp.setAttempts(otp.getAttempts() + 1);

        String submittedHash = hashOtp(userId, purpose, submittedOtp);

        boolean matches = MessageDigest.isEqual(
                HexFormat.of().parseHex(otp.getOtpHash()),
                HexFormat.of().parseHex(submittedHash)
        );

        if (matches) {
            otp.setConsumedAt(now);
            return true;
        }

        return false;
    }

    @Transactional
    public boolean invalidateOtp(UUID otpId) {

        if (otpId == null) {
            throw new IllegalArgumentException("OTP ID is required");
        }

        int updatedRows = otpRepository.invalidateOtp(
                otpId,
                Instant.now()
        );

        return updatedRows == 1;
    }

    private String hashOtp(UUID userId, String purpose, String rawOtp) {

        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(secretKey);

            String value = userId + ":" + purpose + ":" + rawOtp;

            byte[] hash = mac.doFinal(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Unable to securely hash OTP", exception
            );
        }
    }
}