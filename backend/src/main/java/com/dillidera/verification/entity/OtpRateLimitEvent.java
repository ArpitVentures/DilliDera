package com.dillidera.verification.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "otp_rate_limit_events")
public class OtpRateLimitEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 50)
    private String purpose;

    @Column(nullable = false, length = 10)
    private String channel;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected OtpRateLimitEvent() {
    }

    public static OtpRateLimitEvent create(
            UUID userId,
            String purpose,
            String channel
    ) {
        OtpRateLimitEvent event = new OtpRateLimitEvent();
        event.userId = userId;
        event.purpose = purpose;
        event.channel = channel;
        event.createdAt = Instant.now();
        return event;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getChannel() {
        return channel;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
