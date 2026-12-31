package com.dillidera.verification.service;

import com.dillidera.common.exception.OtpRateLimitExceededException;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.verification.delivery.OtpChannel;
import com.dillidera.verification.entity.OtpRateLimitEvent;
import com.dillidera.verification.repository.OtpRateLimitEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class OtpRateLimitService {

    private static final Duration TEN_MINUTES = Duration.ofMinutes(10);
    private static final Duration ONE_HOUR = Duration.ofHours(1);
    private static final Duration ONE_DAY = Duration.ofDays(1);

    private static final long TEN_MINUTE_LIMIT = 3;
    private static final long HOURLY_LIMIT = 5;
    private static final long DAILY_LIMIT = 10;

    private final OtpRateLimitEventRepository eventRepository;
    private final UserRepository userRepository;

    public OtpRateLimitService(
            OtpRateLimitEventRepository eventRepository,
            UserRepository userRepository
    ) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void checkAndRecord(
            UUID userId,
            OtpChannel channel,
            String purpose
    ) {
        if (userId == null || channel == null ||
                purpose == null || purpose.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID, channel and purpose are required"
            );
        }

        userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"
                ));

        Instant now = Instant.now();

        enforceLimit(userId, purpose, now, TEN_MINUTES,
                TEN_MINUTE_LIMIT, "Too many OTP requests. Try again later.");

        enforceLimit(userId, purpose, now, ONE_HOUR,
                HOURLY_LIMIT, "Hourly OTP request limit reached.");

        enforceLimit(userId, purpose, now, ONE_DAY,
                DAILY_LIMIT, "Daily OTP request limit reached.");

        eventRepository.save(
                OtpRateLimitEvent.create(
                        userId,
                        purpose,
                        channel.name()
                )
        );
    }

    private void enforceLimit(
            UUID userId,
            String purpose,
            Instant now,
            Duration window,
            long limit,
            String message
    ) {
        Instant since = now.minus(window);

        long count = eventRepository.countRequestsSince(
                userId, purpose, since
        );

        if (count >= limit) {
            long retryAfter = eventRepository
                    .findFirstByUserIdAndPurposeAndCreatedAtGreaterThanOrderByCreatedAtAsc(
                            userId, purpose, since
                    )
                    .map(event -> Math.max(
                            1,
                            Duration.between(
                                    now,
                                    event.getCreatedAt().plus(window)
                            ).getSeconds()
                    ))
                    .orElse(1L);

            throw new OtpRateLimitExceededException(
                    message,
                    retryAfter
            );
        }
    }
}
