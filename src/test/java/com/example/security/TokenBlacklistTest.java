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

class TokenBlacklistTest {

    private MutableClock clock;
    private TokenBlacklist blacklist;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-07-29T10:00:00Z"));
        blacklist = new TokenBlacklist(clock);
    }

    @Test
    void unknownTokenIsNotContained() {
        assertFalse(blacklist.contains("some.token"));
    }

    @Test
    void blacklistedTokenIsContained() {
        blacklist.blacklist("some.token", clock.instant().plus(Duration.ofMinutes(30)));

        assertTrue(blacklist.contains("some.token"));
    }

    @Test
    void expiredEntryIsEvictedAndNotContained() {
        blacklist.blacklist("some.token", clock.instant().plus(Duration.ofMinutes(30)));
        clock.advance(Duration.ofMinutes(31));

        assertFalse(blacklist.contains("some.token"));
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
