package com.dillidera.identity.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ResendOtpRequest(

        @NotNull(message = "Verification ID is required")
        UUID verificationId

) {
}
