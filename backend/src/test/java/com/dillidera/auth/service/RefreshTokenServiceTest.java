package com.dillidera.auth.service;

import com.dillidera.auth.entity.RefreshToken;
import com.dillidera.auth.repository.RefreshTokenRepository;
import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.entity.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private User user;

    @Mock
    private RefreshToken oldToken;

    private RefreshTokenService refreshTokenService;

    private static final long EXPIRY_DAYS = 30;

    @BeforeEach
    void setUp() {
        refreshTokenService = new RefreshTokenService(
                refreshTokenRepository,
                EXPIRY_DAYS
        );
    }

    @Test
    void shouldIssueRefreshTokenForActiveUser() {

        when(user.getAccountStatus()).thenReturn(AccountStatus.ACTIVE);

        String rawToken = refreshTokenService.issueRefreshToken(user);

        assertNotNull(rawToken);
        assertFalse(rawToken.isBlank());

        ArgumentCaptor<RefreshToken> captor =
                ArgumentCaptor.forClass(RefreshToken.class);

        verify(refreshTokenRepository).save(captor.capture());

        RefreshToken savedToken = captor.getValue();

        assertEquals(user, savedToken.getUser());
        assertNotEquals(rawToken, savedToken.getTokenHash());
        assertEquals(64, savedToken.getTokenHash().length());
        assertNotNull(savedToken.getFamilyId());
        assertTrue(savedToken.getExpiresAt().isAfter(Instant.now()));
    }

    @Test
    void shouldRejectRefreshTokenForInactiveUser() {

        when(user.getAccountStatus()).thenReturn(AccountStatus.PENDING_VERIFICATION);

        assertThrows(
                IllegalArgumentException.class,
                () -> refreshTokenService.issueRefreshToken(user)
        );

        verifyNoInteractions(refreshTokenRepository);
    }

    @Test
    void shouldRejectRefreshTokenForNullUser() {

        assertThrows(
                IllegalArgumentException.class,
                () -> refreshTokenService.issueRefreshToken(null)
        );

        verifyNoInteractions(refreshTokenRepository);
    }

    @Test
    void shouldReturnEmptyForUnknownRefreshToken() {

        when(refreshTokenRepository.findByTokenHashForUpdate(anyString()))
                .thenReturn(Optional.empty());

        Optional<String> result =
                refreshTokenService.rotateRefreshToken("unknown-token");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRotateValidRefreshToken() {

        UUID familyId = UUID.randomUUID();

        when(refreshTokenRepository.findByTokenHashForUpdate(anyString()))
                .thenReturn(Optional.of(oldToken));

        when(oldToken.getRevokedAt()).thenReturn(null);
        when(oldToken.getExpiresAt()).thenReturn(
                Instant.now().plusSeconds(3600)
        );
        when(oldToken.getFamilyId()).thenReturn(familyId);
        when(oldToken.getUser()).thenReturn(user);

        when(user.getAccountStatus()).thenReturn(AccountStatus.ACTIVE);

        when(refreshTokenRepository.saveAndFlush(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Optional<String> result =
                refreshTokenService.rotateRefreshToken("existing-token");

        assertTrue(result.isPresent());
        assertNotEquals("existing-token", result.get());

        verify(oldToken).revoke(any(Instant.class));
        verify(oldToken).markReplacedBy(any());
        verify(refreshTokenRepository).saveAndFlush(any(RefreshToken.class));
    }

    @Test
    void shouldRejectExpiredRefreshToken() {

        when(refreshTokenRepository.findByTokenHashForUpdate(anyString()))
                .thenReturn(Optional.of(oldToken));

        when(oldToken.getRevokedAt()).thenReturn(null);
        when(oldToken.getExpiresAt()).thenReturn(
                Instant.now().minusSeconds(60)
        );

        Optional<String> result =
                refreshTokenService.rotateRefreshToken("expired-token");

        assertTrue(result.isEmpty());

        verify(oldToken).revoke(any(Instant.class));
        verify(refreshTokenRepository, never())
                .saveAndFlush(any(RefreshToken.class));
    }

    @Test
    void shouldDetectReusedRefreshTokenAndRevokeFamily() {

        UUID familyId = UUID.randomUUID();

        when(refreshTokenRepository.findByTokenHashForUpdate(anyString()))
                .thenReturn(Optional.of(oldToken));

        when(oldToken.getRevokedAt()).thenReturn(Instant.now().minusSeconds(30));
        when(oldToken.getFamilyId()).thenReturn(familyId);

        Optional<String> result =
                refreshTokenService.rotateRefreshToken("reused-token");

        assertTrue(result.isEmpty());

        verify(refreshTokenRepository).revokeActiveTokensInFamily(
                eq(familyId),
                any(Instant.class)
        );

        verify(refreshTokenRepository, never())
                .saveAndFlush(any(RefreshToken.class));
    }

    @Test
    void shouldRejectRefreshTokenForInactiveAccount() {

        UUID familyId = UUID.randomUUID();

        when(refreshTokenRepository.findByTokenHashForUpdate(anyString()))
                .thenReturn(Optional.of(oldToken));

        when(oldToken.getRevokedAt()).thenReturn(null);
        when(oldToken.getExpiresAt()).thenReturn(
                Instant.now().plusSeconds(3600)
        );
        when(oldToken.getFamilyId()).thenReturn(familyId);
        when(oldToken.getUser()).thenReturn(user);

        when(user.getAccountStatus()).thenReturn(AccountStatus.SUSPENDED);

        Optional<String> result =
                refreshTokenService.rotateRefreshToken("inactive-user-token");

        assertTrue(result.isEmpty());

        verify(refreshTokenRepository).revokeActiveTokensInFamily(
                eq(familyId),
                any(Instant.class)
        );
    }

    @Test
    void shouldRevokeRefreshTokenOnLogout() {

        when(refreshTokenRepository.findByTokenHashForUpdate(anyString()))
                .thenReturn(Optional.of(oldToken));

        when(oldToken.getRevokedAt()).thenReturn(null);

        boolean result =
                refreshTokenService.revokeRefreshToken("valid-token");

        assertTrue(result);

        verify(oldToken).revoke(any(Instant.class));
    }

    @Test
    void shouldReturnFalseWhenLoggingOutWithUnknownToken() {

        when(refreshTokenRepository.findByTokenHashForUpdate(anyString()))
                .thenReturn(Optional.empty());

        boolean result =
                refreshTokenService.revokeRefreshToken("unknown-token");

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenLoggingOutWithAlreadyRevokedToken() {

        when(refreshTokenRepository.findByTokenHashForUpdate(anyString()))
                .thenReturn(Optional.of(oldToken));

        when(oldToken.getRevokedAt()).thenReturn(Instant.now());

        boolean result =
                refreshTokenService.revokeRefreshToken("revoked-token");

        assertFalse(result);

        verify(oldToken, never()).revoke(any());
    }

    @Test
    void shouldRejectBlankRefreshToken() {

        assertTrue(
                refreshTokenService.rotateRefreshToken(" ").isEmpty()
        );

        assertFalse(
                refreshTokenService.revokeRefreshToken(" ")
        );

        verifyNoInteractions(refreshTokenRepository);
    }
}
