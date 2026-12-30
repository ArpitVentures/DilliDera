package com.dillidera.verification.service;

import java.util.UUID;

public record GeneratedOtp(
        UUID otpId,
        String rawOtp
) {}