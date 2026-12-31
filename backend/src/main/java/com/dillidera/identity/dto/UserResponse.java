package com.dillidera.identity.dto;

import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.entity.User;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email,
        String phoneNumber,
        AccountStatus accountStatus,
        Instant createdAt,
        Set<String> roles
) {

    public static UserResponse from(User user, Set<String> roles) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getAccountStatus(),
                user.getCreatedAt(),
                Set.copyOf(roles)
        );
    }
}