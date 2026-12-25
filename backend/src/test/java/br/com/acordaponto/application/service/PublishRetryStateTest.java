package br.com.acordaponto.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PublishRetryStateTest {

    private static final Instant START = Instant.parse("2026-12-25T22:00:00Z");
    private static final Duration SECOND = Duration.ofSeconds(1);

    private final Clock clock = mock(Clock.class);
    private final PublishRetryState state = new PublishRetryState(clock, SECOND, Duration.ofSeconds(60));

    @Test
    void startsReadyToPublish() {
        assertTrue(state.canPublish());
        assertEquals(new PublishRetryState.Snapshot(false, null, null), state.snapshot());
    }

    @Test
    void waitsAfterAFailureAndIsReadyAgainOnTime() {
        at(START);
        state.onFailure();

        assertEquals(new PublishRetryState.Snapshot(true, START, START.plusSeconds(1)), state.snapshot());
        assertFalse(state.canPublish());
        at(START.plusMillis(999));
        assertFalse(state.canPublish());
        at(START.plusSeconds(1));
        assertTrue(state.canPublish());
    }

    @Test
    void waitDoublesUpToTheLimitAndKeepsTheFirstFailureTime() {
        Instant now = START;
        for (int expected : new int[] {1, 2, 4, 8, 16, 32, 60, 60}) {
            at(now);
            state.onFailure();
            assertEquals(now.plusSeconds(expected), state.snapshot().retryAt());
            now = state.snapshot().retryAt();
        }
        assertEquals(START, state.snapshot().pausedAt());
    }

    @Test
    void successClearsTheWait() {
        at(START);
        state.onFailure();
        state.onFailure();

        state.onSuccess();

        assertTrue(state.canPublish());
        assertFalse(state.snapshot().paused());
        state.onFailure();
        assertEquals(START.plusSeconds(1), state.snapshot().retryAt());
    }

    @ParameterizedTest
    @CsvSource({"PT0S, PT60S", "PT-1S, PT60S", "PT2S, PT1S"})
    void rejectsInvalidDelays(Duration initial, Duration max) {
        assertThrows(IllegalArgumentException.class, () -> new PublishRetryState(Clock.systemUTC(), initial, max));
    }

    @Test
    void requiresAClock() {
        assertThrows(NullPointerException.class, () -> new PublishRetryState(null, SECOND, SECOND));
    }

    private void at(Instant instant) {
        when(clock.instant()).thenReturn(instant);
    }
}
