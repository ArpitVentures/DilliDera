package com.dillidera.auth.service;

import com.dillidera.auth.dto.AuthTokenResponse;
import com.dillidera.auth.dto.LoginOtpRequest;
import com.dillidera.auth.dto.LoginOtpResponse;
import com.dillidera.auth.dto.VerifyLoginOtpRequest;
import com.dillidera.identity.entity.AccountStatus;
import com.dillidera.identity.entity.Role;
import com.dillidera.identity.entity.User;
import com.dillidera.identity.entity.UserRole;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.identity.repository.UserRoleRepository;
import com.dillidera.verification.delivery.OtpChannel;
import com.dillidera.verification.entity.VerificationOtp;
import com.dillidera.verification.service.OtpIssuanceService;
import com.dillidera.verification.service.OtpPurpose;
import com.dillidera.verification.service.OtpService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private OtpIssuanceService otpIssuanceService;

    @Mock
    private OtpService otpService;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    private AuthenticationService authenticationService;

    private UUID userId;
    private UUID verificationId;

    private static final String PHONE = "9876543210";
    private static final String FULL_PHONE = "+919876543210";
    private static final long ACCESS_TOKEN_EXPIRY = 900;

    @BeforeEach
    void setUp() {

        userId = UUID.randomUUID();
        verificationId = UUID.randomUUID();

        authenticationService = new AuthenticationService(
                userRepository,
                userRoleRepository,
                otpIssuanceService,
                otpService,
                jwtService,
                refreshTokenService,
                ACCESS_TOKEN_EXPIRY
        );
    }

    @Test
    void shouldIssueLoginOtpForActiveVerifiedUser() {

        User user = mock(User.class);

        when(user.getId()).thenReturn(userId);
        when(user.getPhoneNumber()).thenReturn(FULL_PHONE);
        when(user.getAccountStatus()).thenReturn(AccountStatus.ACTIVE);
        when(user.getPhoneVerifiedAt()).thenReturn(Instant.now());

        when(userRepository.findByPhoneNumber(FULL_PHONE))
                .thenReturn(Optional.of(user));

        when(otpIssuanceService.issueOtp(
                userId,
                OtpChannel.SMS,
                FULL_PHONE,
                OtpPurpose.LOGIN
        )).thenReturn(verificationId);

        LoginOtpResponse response =
                authenticationService.requestLoginOtp(
                        new LoginOtpRequest(PHONE)
                );

        assertEquals(300, response.expiresInSeconds());
        assertTrue(response.maskedPhoneNumber().endsWith("3210"));
        assertEquals(verificationId, response.verificationId());

        verify(otpIssuanceService).issueOtp(
                userId,
                OtpChannel.SMS,
                FULL_PHONE,
                OtpPurpose.LOGIN
        );
    }

    @Test
    void shouldNotIssueOtpForUnknownUser() {

        when(userRepository.findByPhoneNumber(FULL_PHONE))
                .thenReturn(Optional.empty());

        LoginOtpResponse response =
                authenticationService.requestLoginOtp(
                        new LoginOtpRequest(PHONE)
                );

        assertEquals(300, response.expiresInSeconds());
        assertNotNull(response.verificationId());

        verifyNoInteractions(otpIssuanceService);
    }

    @Test
    void shouldNotIssueOtpForUnverifiedUser() {

        User user = mock(User.class);

        when(user.getAccountStatus()).thenReturn(AccountStatus.ACTIVE);
        when(user.getPhoneVerifiedAt()).thenReturn(null);

        when(userRepository.findByPhoneNumber(FULL_PHONE))
                .thenReturn(Optional.of(user));

        LoginOtpResponse response =
                authenticationService.requestLoginOtp(
                        new LoginOtpRequest(PHONE)
                );

        assertNotNull(response.verificationId());

        verifyNoInteractions(otpIssuanceService);
    }

    @Test
    void shouldNotIssueOtpForInactiveUser() {

        User user = mock(User.class);

        when(user.getAccountStatus())
                .thenReturn(AccountStatus.PENDING_VERIFICATION);

        when(userRepository.findByPhoneNumber(FULL_PHONE))
                .thenReturn(Optional.of(user));

        LoginOtpResponse response =
                authenticationService.requestLoginOtp(
                        new LoginOtpRequest(PHONE)
                );

        assertNotNull(response.verificationId());

        verifyNoInteractions(otpIssuanceService);
    }

    @Test
    void shouldVerifyLoginOtpAndGenerateTokensSuccessfully() {

        VerificationOtp otp = mock(VerificationOtp.class);
        User user = mock(User.class);
        UserRole userRole = mock(UserRole.class);
        Role role = mock(Role.class);

        when(otpService.getOtpById(verificationId))
                .thenReturn(otp);

        when(otp.getPurpose()).thenReturn(OtpPurpose.LOGIN);
        when(otp.getUserId()).thenReturn(userId);

        when(user.getId()).thenReturn(userId);
        when(user.getAccountStatus()).thenReturn(AccountStatus.ACTIVE);
        when(user.getPhoneVerifiedAt()).thenReturn(Instant.now());

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(otpService.verifyOtp(
                verificationId,
                userId,
                OtpPurpose.LOGIN,
                "123456"
        )).thenReturn(true);

        when(userRole.getRole()).thenReturn(role);
        when(role.getRoleName()).thenReturn("TENANT");

        when(userRoleRepository.findByUser_Id(userId))
                .thenReturn(List.of(userRole));

        when(jwtService.generateAccessToken(
                userId,
                Set.of("TENANT")
        )).thenReturn("mock-access-token");

        when(refreshTokenService.issueRefreshToken(user))
                .thenReturn("mock-refresh-token");

        AuthTokenResponse response =
                authenticationService.verifyLoginOtp(
                        new VerifyLoginOtpRequest(
                                verificationId,
                                "123456"
                        )
                );

        assertNotNull(response);
        assertEquals("mock-access-token", response.accessToken());
        assertEquals("mock-refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900, response.expiresInSeconds());
        assertEquals(Set.of("TENANT"), response.roles());

        verify(jwtService).generateAccessToken(
                userId,
                Set.of("TENANT")
        );

        verify(refreshTokenService).issueRefreshToken(user);
    }

    @Test
    void shouldRejectWrongOtpPurpose() {

        VerificationOtp otp = mock(VerificationOtp.class);

        when(otpService.getOtpById(verificationId))
                .thenReturn(otp);

        when(otp.getPurpose())
                .thenReturn(OtpPurpose.PHONE_VERIFICATION);

        AuthTokenResponse response =
                authenticationService.verifyLoginOtp(
                        new VerifyLoginOtpRequest(
                                verificationId,
                                "123456"
                        )
                );

        assertNull(response);

        verifyNoInteractions(userRepository);
        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);
    }

    @Test
    void shouldRejectMissingOtp() {

        AuthTokenResponse response =
                authenticationService.verifyLoginOtp(
                        new VerifyLoginOtpRequest(
                                verificationId,
                                null
                        )
                );

        assertNull(response);

        verifyNoInteractions(otpService);
        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);
    }

    @Test
    void shouldRejectInvalidOtpWithoutGeneratingTokens() {

        VerificationOtp otp = mock(VerificationOtp.class);
        User user = mock(User.class);

        when(otpService.getOtpById(verificationId))
                .thenReturn(otp);

        when(otp.getPurpose()).thenReturn(OtpPurpose.LOGIN);
        when(otp.getUserId()).thenReturn(userId);

        when(user.getId()).thenReturn(userId);
        when(user.getAccountStatus()).thenReturn(AccountStatus.ACTIVE);
        when(user.getPhoneVerifiedAt()).thenReturn(Instant.now());

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(otpService.verifyOtp(
                verificationId,
                userId,
                OtpPurpose.LOGIN,
                "123456"
        )).thenReturn(false);

        AuthTokenResponse response =
                authenticationService.verifyLoginOtp(
                        new VerifyLoginOtpRequest(
                                verificationId,
                                "123456"
                        )
                );

        assertNull(response);

        verifyNoInteractions(jwtService);
        verifyNoInteractions(refreshTokenService);
    }
}