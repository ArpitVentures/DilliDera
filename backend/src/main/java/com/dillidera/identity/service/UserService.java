package com.dillidera.identity.service;

import com.dillidera.identity.dto.RegisterUserRequest;
import com.dillidera.identity.dto.UserResponse;
import com.dillidera.identity.entity.Role;
import com.dillidera.identity.entity.User;
import com.dillidera.identity.entity.UserRole;
import com.dillidera.identity.repository.RoleRepository;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.identity.repository.UserRoleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final String DEFAULT_ROLE = "TENANT";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Transactional
    public UserResponse registerUser(RegisterUserRequest request) {

        String fullName = request.fullName().trim();

        String email = request.email() == null
                ? null
                : request.email().trim().toLowerCase(Locale.ROOT);

        String phoneNumber = request.phoneNumber() == null
                ? null
                : request.phoneNumber().trim();

        if ((email == null || email.isBlank())
                && (phoneNumber == null || phoneNumber.isBlank())) {
            throw new IllegalArgumentException(
                    "Either email or phone number is required"
            );
        }

        // Check duplicate email.
        if (email != null && !email.isBlank()
                && userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists"
            );
        }

        // Check duplicate phone number.
        if (phoneNumber != null && !phoneNumber.isBlank()
                && userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException(
                    "An account with this phone number already exists"
            );
        }

        // Find the default TENANT role.
        Role tenantRole = roleRepository.findByRoleName(DEFAULT_ROLE)
                .orElseThrow(() -> new IllegalStateException(
                        "Default TENANT role was not found"
                ));

        // Create the user.
        User user = new User(
                fullName,
                email == null || email.isBlank() ? null : email,
                phoneNumber == null || phoneNumber.isBlank()
                        ? null
                        : phoneNumber
        );

        // Save user first to generate its UUID.
        User savedUser = userRepository.save(user);

        // Assign the default TENANT role.
        UserRole userRole = new UserRole(savedUser, tenantRole);
        userRoleRepository.save(userRole);

        return UserResponse.from(savedUser);
    }
}
