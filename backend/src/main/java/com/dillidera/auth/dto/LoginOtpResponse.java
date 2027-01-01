package com.dillidera.auth.dto;

import java.util.UUID;

public record LoginOtpResponse(
        String message,
        String maskedPhoneNumber,
        long expiresInSeconds,
        UUID verificationId
) {}