package com.example.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginAttemptServiceTest {

    private MutableClock clock;
    private LoginAttemptService service;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-07-29T10:00:00Z"));
        service = new LoginAttemptService(clock);
    }

    @Test
    void notBlockedBeforeThreeFailures() {
        service.loginFailed("john");
        service.loginFailed("john");

        assertFalse(service.isBlocked("john"));
    }

    @Test
    void blocksOnThirdFailure() {
        service.loginFailed("john");
        service.loginFailed("john");
        service.loginFailed("john");

        assertTrue(service.isBlocked("john"));
    }

    @Test
    void successResetsAttempts() {
        service.loginFailed("john");
        service.loginFailed("john");
        service.loginSucceeded("john");

        service.loginFailed("john");

        assertFalse(service.isBlocked("john"));
    }

    @Test
    void blockLapsesAfterFiveMinutes() {
        service.loginFailed("john");
        service.loginFailed("john");
        service.loginFailed("john");
        assertTrue(service.isBlocked("john"));

        clock.advance(Duration.ofMinutes(5).plusSeconds(1));

        assertFalse(service.isBlocked("john"));
    }

    @Test
    void countStartsFreshAfterBlockLapses() {
        service.loginFailed("john");
        service.loginFailed("john");
        service.loginFailed("john");
        clock.advance(Duration.ofMinutes(5).plusSeconds(1));

        service.loginFailed("john");

        assertFalse(service.isBlocked("john"));
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        void advance(Duration duration) {
            instant = instant.plus(duration);
        }

        @Override
        public Instant instant() {
            return instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
