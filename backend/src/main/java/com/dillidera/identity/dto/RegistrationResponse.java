
package com.dillidera.identity.dto;

import com.dillidera.identity.entity.AccountStatus;

import java.util.UUID;

public record RegistrationResponse(
        UUID userId,
        UUID verificationId,
        String phoneNumber,
        long expiresInSeconds,
        AccountStatus accountStatus
) {
}
