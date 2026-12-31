package com.dillidera.identity.dto;

import com.dillidera.identity.entity.AccountStatus;

public record PhoneVerificationResponse(
        String message,
        AccountStatus accountStatus
) {
}
