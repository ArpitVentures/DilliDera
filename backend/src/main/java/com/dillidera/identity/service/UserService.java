package com.dillidera.identity.service;

import com.dillidera.identity.dto.RegisterUserRequest;
import com.dillidera.identity.dto.UserResponse;
import com.dillidera.identity.entity.Role;
import com.dillidera.identity.entity.User;
import com.dillidera.identity.entity.UserRole;
import com.dillidera.identity.repository.RoleRepository;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.identity.repository.UserRoleRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dillidera.common.exception.ConflictException;

import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final String DEFAULT_ROLE = "TENANT";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse registerUser(RegisterUserRequest request) {

        String fullName = request.fullName().trim();

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        String phoneNumber = request.phoneNumber() == null
                || request.phoneNumber().isBlank()
                ? null
                : request.phoneNumber().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException(
                    "An account with this email already exists"
            );
        }

        if (phoneNumber != null
                && userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ConflictException(
                    "An account with this phone number already exists"
            );
        }

        Role tenantRole = roleRepository.findByRoleName(DEFAULT_ROLE)
                .orElseThrow(() -> new IllegalStateException(
                        "Default TENANT role was not found"
                ));

        User user = new User(
                fullName,
                email,
                phoneNumber
        );

        String passwordHash = passwordEncoder.encode(request.password());

        user.setPasswordHash(passwordHash);

        User savedUser = userRepository.save(user);

        UserRole userRole = new UserRole(savedUser, tenantRole);

        userRoleRepository.save(userRole);

        return UserResponse.from(savedUser);
    }
}
