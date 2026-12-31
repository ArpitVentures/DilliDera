package com.dillidera.auth.dto;

import java.util.Set;

public record AuthTokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        Set<String> roles
) {
    public AuthTokenResponse {
        roles = Set.copyOf(roles);
    }
}
