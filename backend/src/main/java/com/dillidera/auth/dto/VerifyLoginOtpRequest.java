package com.dillidera.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record VerifyLoginOtpRequest(

        @NotNull(message = "Verification ID is required")
        UUID verificationId,

        @NotBlank(message = "OTP is required")
        @Pattern(
                regexp = "^\\d{6}$",
                message = "OTP must contain exactly 6 digits"
        )
        String otp

) {}