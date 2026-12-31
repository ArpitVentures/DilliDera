package com.dillidera.auth.dto;

public record LoginOtpResponse(
        String message,
        String maskedPhoneNumber,
        long expiresInSeconds
) {}