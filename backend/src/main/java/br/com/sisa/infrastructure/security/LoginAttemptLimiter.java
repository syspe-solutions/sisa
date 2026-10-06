package br.com.sisa.infrastructure.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Slows down password guessing: after {@link #MAX_FAILURES} wrong passwords for the same key
 * (email + client address) within the window, further attempts are refused until it expires.
 * Kept in memory — fine for a single instance; swap for a shared store if the API is scaled out.
 */
public class LoginAttemptLimiter {

    static final int MAX_FAILURES = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private record Attempts(int failures, Instant windowStart) {
    }

    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptLimiter() {
        this(Clock.systemUTC());
    }

    LoginAttemptLimiter(Clock clock) {
        this.clock = clock;
    }

    public boolean isBlocked(String key) {
        Attempts current = attempts.get(key);
        if (current == null) {
            return false;
        }
        if (expired(current)) {
            attempts.remove(key);
            return false;
        }
        return current.failures() >= MAX_FAILURES;
    }

    public void recordFailure(String key) {
        Instant now = clock.instant();
        attempts.merge(key, new Attempts(1, now), (old, ignored) ->
                expired(old) ? new Attempts(1, now) : new Attempts(old.failures() + 1, old.windowStart()));
    }

    public void reset(String key) {
        attempts.remove(key);
    }

    public Duration retryAfter(String key) {
        Attempts current = attempts.get(key);
        if (current == null) {
            return Duration.ZERO;
        }
        Duration remaining = WINDOW.minus(Duration.between(current.windowStart(), clock.instant()));
        return remaining.isNegative() ? Duration.ZERO : remaining;
    }

    private boolean expired(Attempts current) {
        return Duration.between(current.windowStart(), clock.instant()).compareTo(WINDOW) >= 0;
    }
}
