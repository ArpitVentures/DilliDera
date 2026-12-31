package com.dillidera.verification.repository;

import com.dillidera.verification.entity.OtpRateLimitEvent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface OtpRateLimitEventRepository
        extends JpaRepository<OtpRateLimitEvent, UUID> {

    @Query("""
            SELECT COUNT(event)
            FROM OtpRateLimitEvent event
            WHERE event.userId = :userId
              AND event.purpose = :purpose
              AND event.createdAt > :since
            """)
    long countRequestsSince(
            @Param("userId") UUID userId,
            @Param("purpose") String purpose,
            @Param("since") Instant since
    );

    Optional<OtpRateLimitEvent>
    findFirstByUserIdAndPurposeAndCreatedAtGreaterThanOrderByCreatedAtAsc(
            UUID userId,
            String purpose,
            Instant since
    );
}