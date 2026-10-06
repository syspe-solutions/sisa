package br.com.sisa.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class LoginAttemptLimiterTest {

    private static final class MutableClock extends Clock {
        Instant now = Instant.parse("2026-10-06T12:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    private final MutableClock clock = new MutableClock();
    private final LoginAttemptLimiter limiter = new LoginAttemptLimiter(clock);

    private void fail(String key, int times) {
        for (int i = 0; i < times; i++) {
            limiter.recordFailure(key);
        }
    }

    @Test
    void shouldAllowAttemptsUntilTheLimitIsReached() {
        fail("a", LoginAttemptLimiter.MAX_FAILURES - 1);
        assertThat(limiter.isBlocked("a")).isFalse();

        fail("a", 1);
        assertThat(limiter.isBlocked("a")).isTrue();
    }

    @Test
    void shouldTrackEachKeySeparately() {
        fail("a", LoginAttemptLimiter.MAX_FAILURES);

        assertThat(limiter.isBlocked("a")).isTrue();
        assertThat(limiter.isBlocked("b")).isFalse();
    }

    @Test
    void shouldUnblockOnceTheWindowHasPassed() {
        fail("a", LoginAttemptLimiter.MAX_FAILURES);
        clock.now = clock.now.plus(LoginAttemptLimiter.WINDOW).plusSeconds(1);

        assertThat(limiter.isBlocked("a")).isFalse();
    }

    @Test
    void shouldStartAFreshWindowAfterTheOldOneExpired() {
        fail("a", LoginAttemptLimiter.MAX_FAILURES - 1);
        clock.now = clock.now.plus(LoginAttemptLimiter.WINDOW).plusSeconds(1);

        fail("a", 1);

        assertThat(limiter.isBlocked("a")).isFalse();
    }

    @Test
    void shouldForgetFailuresAfterASuccessfulSignIn() {
        fail("a", LoginAttemptLimiter.MAX_FAILURES - 1);
        limiter.reset("a");
        fail("a", LoginAttemptLimiter.MAX_FAILURES - 1);

        assertThat(limiter.isBlocked("a")).isFalse();
    }

    @Test
    void shouldReportHowLongUntilTheBlockEnds() {
        fail("a", LoginAttemptLimiter.MAX_FAILURES);
        clock.now = clock.now.plus(Duration.ofMinutes(5));

        assertThat(limiter.retryAfter("a")).isEqualTo(Duration.ofMinutes(10));
        assertThat(limiter.retryAfter("unknown")).isEqualTo(Duration.ZERO);
    }
}
