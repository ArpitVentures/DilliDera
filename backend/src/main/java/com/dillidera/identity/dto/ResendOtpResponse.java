package com.dillidera.identity.dto;

import java.util.UUID;

public record ResendOtpResponse(
        String message,
        UUID verificationId,
        String phoneNumber,
        long expiresInSeconds
) {}
