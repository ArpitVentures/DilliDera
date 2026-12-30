package com.dillidera.verification.repository;

import com.dillidera.verification.entity.VerificationOtp;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface VerificationOtpRepository
        extends JpaRepository<VerificationOtp, UUID> {

    Optional<VerificationOtp>
    findTopByUserIdAndPurposeAndConsumedAtIsNullAndInvalidatedAtIsNullOrderByCreatedAtDesc(
            UUID userId,
            String purpose
    );

    Optional<VerificationOtp>
    findTopByUserIdAndPurposeOrderByCreatedAtDesc(
            UUID userId,
            String purpose
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT otp
        FROM VerificationOtp otp
        WHERE otp.id = :otpId
        """)
    Optional<VerificationOtp> findByIdForUpdate(
            @Param("otpId") UUID otpId
    );

    @Modifying
    @Query("""
    UPDATE VerificationOtp otp
    SET otp.invalidatedAt = :invalidatedAt
    WHERE otp.id = :otpId
      AND otp.consumedAt IS NULL
      AND otp.invalidatedAt IS NULL
    """)
    int invalidateOtp(
            @Param("otpId") UUID otpId,
            @Param("invalidatedAt") Instant invalidatedAt
    );

}