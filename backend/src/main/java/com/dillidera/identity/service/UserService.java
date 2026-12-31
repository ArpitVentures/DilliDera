package com.dillidera.identity.service;

import com.dillidera.common.exception.ConflictException;
import com.dillidera.identity.dto.RegisterUserRequest;
import com.dillidera.identity.dto.UserResponse;
import com.dillidera.identity.entity.InitialAccountType;
import com.dillidera.identity.entity.Role;
import com.dillidera.identity.entity.User;
import com.dillidera.identity.entity.UserRole;
import com.dillidera.identity.repository.RoleRepository;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.identity.repository.UserRoleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final String INDIA_COUNTRY_CODE = "+91";

    private static final Map<InitialAccountType, String> ROLE_MAPPING = Map.of(
            InitialAccountType.HOME_SEEKER, "TENANT",
            InitialAccountType.PROPERTY_OWNER, "PROPERTY_OWNER"
    );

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
                || request.email().isBlank()
                ? null
                : request.email().trim().toLowerCase(Locale.ROOT);

        String phoneNumber = INDIA_COUNTRY_CODE
                + request.phoneNumber().trim();

        if (email != null && userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException(
                    "An account with this email already exists"
            );
        }

        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ConflictException(
                    "An account with this phone number already exists"
            );
        }

        User user = new User(
                fullName,
                email,
                phoneNumber
        );

        User savedUser = userRepository.save(user);

        Set<InitialAccountType> accountTypes = request.accountTypes();
        Set<String> assignedRoles = new HashSet<>();

        for (InitialAccountType accountType : accountTypes) {

            String roleName = ROLE_MAPPING.get(accountType);

            if (roleName == null) {
                throw new IllegalArgumentException(
                        "Unsupported account type: " + accountType
                );
            }

            Role role = roleRepository.findByRoleName(roleName)
                    .orElseThrow(() -> new IllegalStateException(
                            "Required role was not found: " + roleName
                    ));

            UserRole userRole = new UserRole(savedUser, role);

            userRoleRepository.save(userRole);
            assignedRoles.add(roleName);
        }

        return UserResponse.from(savedUser, assignedRoles);
    }
}