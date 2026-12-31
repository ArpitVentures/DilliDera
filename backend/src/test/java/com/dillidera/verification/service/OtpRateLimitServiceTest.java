package com.dillidera.verification.service;

import com.dillidera.common.exception.OtpRateLimitExceededException;
import com.dillidera.identity.entity.User;
import com.dillidera.identity.repository.UserRepository;
import com.dillidera.verification.delivery.OtpChannel;
import com.dillidera.verification.entity.OtpRateLimitEvent;
import com.dillidera.verification.repository.OtpRateLimitEventRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpRateLimitServiceTest {

    @Mock
    private OtpRateLimitEventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    private OtpRateLimitService rateLimitService;

    private UUID userId;

    private static final String PURPOSE = "PHONE_VERIFICATION";

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        rateLimitService = new OtpRateLimitService(
                eventRepository,
                userRepository
        );
    }

    private void allowUser() {
        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.of(mock(User.class)));
    }

    private void allowRequests() {
        when(eventRepository.countRequestsSince(
                eq(userId), eq(PURPOSE), any(Instant.class)
        )).thenReturn(0L);
    }

    @Test
    void shouldAllowRequestWhenWithinAllLimits() {

        allowUser();
        allowRequests();

        assertDoesNotThrow(() ->
                rateLimitService.checkAndRecord(
                        userId,
                        OtpChannel.SMS,
                        PURPOSE
                )
        );

        verify(eventRepository).save(any(OtpRateLimitEvent.class));
    }

    @Test
    void shouldRejectWhenTenMinuteLimitReached() {

        allowUser();

        when(eventRepository.countRequestsSince(
                eq(userId), eq(PURPOSE), any(Instant.class)
        )).thenReturn(3L);

        when(eventRepository
                .findFirstByUserIdAndPurposeAndCreatedAtGreaterThanOrderByCreatedAtAsc(
                        eq(userId), eq(PURPOSE), any(Instant.class)
                ))
                .thenReturn(Optional.of(
                        OtpRateLimitEvent.create(
                                userId,
                                PURPOSE,
                                "SMS"
                        )
                ));

        assertThrows(
                OtpRateLimitExceededException.class,
                () -> rateLimitService.checkAndRecord(
                        userId,
                        OtpChannel.SMS,
                        PURPOSE
                )
        );

        verify(eventRepository, never())
                .save(any(OtpRateLimitEvent.class));
    }

    @Test
    void shouldRejectWhenHourlyLimitReached() {

        allowUser();

        when(eventRepository.countRequestsSince(
                eq(userId), eq(PURPOSE), any(Instant.class)
        ))
                .thenReturn(0L, 5L);

        when(eventRepository
                .findFirstByUserIdAndPurposeAndCreatedAtGreaterThanOrderByCreatedAtAsc(
                        eq(userId), eq(PURPOSE), any(Instant.class)
                ))
                .thenReturn(Optional.of(
                        OtpRateLimitEvent.create(
                                userId,
                                PURPOSE,
                                "SMS"
                        )
                ));

        assertThrows(
                OtpRateLimitExceededException.class,
                () -> rateLimitService.checkAndRecord(
                        userId,
                        OtpChannel.SMS,
                        PURPOSE
                )
        );

        verify(eventRepository, never())
                .save(any(OtpRateLimitEvent.class));
    }

    @Test
    void shouldRejectWhenDailyLimitReached() {

        allowUser();

        when(eventRepository.countRequestsSince(
                eq(userId), eq(PURPOSE), any(Instant.class)
        ))
                .thenReturn(0L, 0L, 10L);

        when(eventRepository
                .findFirstByUserIdAndPurposeAndCreatedAtGreaterThanOrderByCreatedAtAsc(
                        eq(userId), eq(PURPOSE), any(Instant.class)
                ))
                .thenReturn(Optional.of(
                        OtpRateLimitEvent.create(
                                userId,
                                PURPOSE,
                                "SMS"
                        )
                ));

        assertThrows(
                OtpRateLimitExceededException.class,
                () -> rateLimitService.checkAndRecord(
                        userId,
                        OtpChannel.SMS,
                        PURPOSE
                )
        );

        verify(eventRepository, never())
                .save(any(OtpRateLimitEvent.class));
    }

    @Test
    void shouldRejectNullUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> rateLimitService.checkAndRecord(
                        null,
                        OtpChannel.SMS,
                        PURPOSE
                )
        );

        verifyNoInteractions(userRepository, eventRepository);
    }

    @Test
    void shouldRejectNullChannel() {

        assertThrows(
                IllegalArgumentException.class,
                () -> rateLimitService.checkAndRecord(
                        userId,
                        null,
                        PURPOSE
                )
        );
    }

    @Test
    void shouldRejectBlankPurpose() {

        assertThrows(
                IllegalArgumentException.class,
                () -> rateLimitService.checkAndRecord(
                        userId,
                        OtpChannel.SMS,
                        " "
                )
        );
    }

    @Test
    void shouldRejectUnknownUser() {

        when(userRepository.findByIdForUpdate(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> rateLimitService.checkAndRecord(
                        userId,
                        OtpChannel.SMS,
                        PURPOSE
                )
        );

        verifyNoInteractions(eventRepository);
    }
}
