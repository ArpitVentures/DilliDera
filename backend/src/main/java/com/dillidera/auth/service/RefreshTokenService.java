package com.dillidera.auth.service;

import com.dillidera.auth.entity.RefreshToken;
import com.dillidera.auth.repository.RefreshTokenRepository;
import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.entity.User;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshTokenExpiryDays;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${dillidera.jwt.refresh-token-expiry-days}")
            long refreshTokenExpiryDays
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenExpiryDays = refreshTokenExpiryDays;
    }

    @Transactional
    public String issueRefreshToken(User user) {

        if (user == null || user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Active user is required");
        }

        UUID familyId = UUID.randomUUID();

        String rawToken = generateSecureToken();

        RefreshToken refreshToken = new RefreshToken(
                user,
                hashToken(rawToken),
                familyId,
                Instant.now().plus(refreshTokenExpiryDays, ChronoUnit.DAYS)
        );

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional
    public Optional<String> rotateRefreshToken(String presentedToken) {

        if (presentedToken == null || presentedToken.isBlank()) {
            return Optional.empty();
        }

        String tokenHash = hashToken(presentedToken);

        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElse(null);

        if (oldToken == null) {
            return Optional.empty();
        }

        Instant now = Instant.now();

        if (oldToken.getRevokedAt() != null) {

            refreshTokenRepository.revokeActiveTokensInFamily(
                    oldToken.getFamilyId(),
                    now
            );

            return Optional.empty();
        }

        if (!oldToken.getExpiresAt().isAfter(now)) {
            oldToken.revoke(now);
            return Optional.empty();
        }

        User user = oldToken.getUser();

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {

            refreshTokenRepository.revokeActiveTokensInFamily(
                    oldToken.getFamilyId(),
                    now
            );

            return Optional.empty();
        }

        String newRawToken = generateSecureToken();

        RefreshToken newToken = new RefreshToken(
                user,
                hashToken(newRawToken),
                oldToken.getFamilyId(),
                now.plus(refreshTokenExpiryDays, ChronoUnit.DAYS)
        );

        refreshTokenRepository.saveAndFlush(newToken);

        oldToken.revoke(now);
        oldToken.markReplacedBy(newToken.getId());

        return Optional.of(newRawToken);
    }

    @Transactional
    public boolean revokeRefreshToken(String presentedToken) {

        if (presentedToken == null || presentedToken.isBlank()) {
            return false;
        }

        String tokenHash = hashToken(presentedToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElse(null);

        if (refreshToken == null || refreshToken.getRevokedAt() != null) {
            return false;
        }

        refreshToken.revoke(Instant.now());

        return true;
    }

    private String generateSecureToken() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    private String hashToken(String rawToken) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }
}
