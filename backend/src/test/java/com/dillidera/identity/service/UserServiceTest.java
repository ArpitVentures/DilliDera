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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    private UserService userService;

    private Role tenantRole;
    private Role ownerRole;

    @BeforeEach
    void setUp() {
        userService = new UserService(
                userRepository,
                roleRepository,
                userRoleRepository
        );

        tenantRole = mock(Role.class);
        ownerRole = mock(Role.class);
    }

    private RegisterUserRequest createRequest(
            Set<InitialAccountType> accountTypes
    ) {
        return new RegisterUserRequest(
                "  Arpit Srivastava  ",
                "9876543210",
                "  ARPIT@EXAMPLE.COM  ",
                accountTypes
        );
    }

    @Test
    void shouldAssignTenantRoleForHomeSeeker() {

        UUID userId = UUID.randomUUID();

        when(roleRepository.findByRoleName("TENANT"))
                .thenReturn(Optional.of(tenantRole));

        User savedUser = mock(User.class);

        when(savedUser.getId()).thenReturn(userId);
        when(savedUser.getFullName()).thenReturn("Arpit Srivastava");
        when(savedUser.getEmail()).thenReturn("arpit@example.com");
        when(savedUser.getPhoneNumber()).thenReturn("+919876543210");

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        RegisterUserRequest request = createRequest(
                Set.of(InitialAccountType.HOME_SEEKER)
        );

        UserResponse response = userService.registerUser(request);

        assertEquals(userId, response.id());
        assertEquals(Set.of("TENANT"), response.roles());

        verify(userRoleRepository).save(any(UserRole.class));
    }

    @Test
    void shouldAssignPropertyOwnerRole() {

        User savedUser = mock(User.class);

        when(savedUser.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(roleRepository.findByRoleName("PROPERTY_OWNER"))
                .thenReturn(Optional.of(ownerRole));

        UserResponse response = userService.registerUser(
                createRequest(Set.of(InitialAccountType.PROPERTY_OWNER))
        );

        assertEquals(Set.of("PROPERTY_OWNER"), response.roles());

        verify(userRoleRepository).save(any(UserRole.class));
    }

    @Test
    void shouldAssignBothRolesWhenBothAccountTypesAreSelected() {

        User savedUser = mock(User.class);

        when(savedUser.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(roleRepository.findByRoleName("TENANT"))
                .thenReturn(Optional.of(tenantRole));

        when(roleRepository.findByRoleName("PROPERTY_OWNER"))
                .thenReturn(Optional.of(ownerRole));

        UserResponse response = userService.registerUser(
                createRequest(Set.of(
                        InitialAccountType.HOME_SEEKER,
                        InitialAccountType.PROPERTY_OWNER
                ))
        );

        assertEquals(
                Set.of("TENANT", "PROPERTY_OWNER"),
                response.roles()
        );

        verify(userRoleRepository, times(2)).save(any(UserRole.class));
    }

    @Test
    void shouldThrowConflictWhenEmailAlreadyExists() {

        when(userRepository.existsByEmailIgnoreCase("arpit@example.com"))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> userService.registerUser(
                        createRequest(Set.of(InitialAccountType.HOME_SEEKER))
                )
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(roleRepository, userRoleRepository);
    }

    @Test
    void shouldThrowConflictWhenPhoneNumberAlreadyExists() {

        when(userRepository.existsByPhoneNumber("+919876543210"))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> userService.registerUser(
                        createRequest(Set.of(InitialAccountType.HOME_SEEKER))
                )
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(roleRepository, userRoleRepository);
    }

    @Test
    void shouldThrowExceptionWhenRequiredRoleDoesNotExist() {

        User savedUser = mock(User.class);

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(roleRepository.findByRoleName("TENANT"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                () -> userService.registerUser(
                        createRequest(Set.of(InitialAccountType.HOME_SEEKER))
                )
        );

        verify(userRoleRepository, never()).save(any(UserRole.class));
    }

    @Test
    void shouldNormalizeEmailAndPhoneNumber() {

        User savedUser = mock(User.class);

        when(savedUser.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(roleRepository.findByRoleName("TENANT"))
                .thenReturn(Optional.of(tenantRole));

        userService.registerUser(
                createRequest(Set.of(InitialAccountType.HOME_SEEKER))
        );

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User capturedUser = captor.getValue();

        assertEquals("Arpit Srivastava", capturedUser.getFullName());
        assertEquals("arpit@example.com", capturedUser.getEmail());
        assertEquals("+919876543210", capturedUser.getPhoneNumber());
    }

    @Test
    void shouldAllowNullEmail() {

        User savedUser = mock(User.class);

        when(savedUser.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(roleRepository.findByRoleName("TENANT"))
                .thenReturn(Optional.of(tenantRole));

        RegisterUserRequest request = new RegisterUserRequest(
                "Arpit Srivastava",
                "9876543210",
                null,
                Set.of(InitialAccountType.HOME_SEEKER)
        );

        UserResponse response = userService.registerUser(request);

        assertNotNull(response);
        verify(userRepository).save(any(User.class));
    }
}
