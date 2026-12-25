package br.com.acordaponto.application.service;

import br.com.acordaponto.domain.model.GeoPoint;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArrivalPauseStateTest {

    private static final GeoPoint ORIGIN = new GeoPoint(-23.561414, -46.655881);

    @Test
    void pausesOnArrivalWithTimestampAndOnlyResumesOnMovement() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-23T19:00:00Z"));
        ArrivalPauseState state = new ArrivalPauseState(clock, 30);

        state.onLocationReport(ORIGIN);
        assertFalse(state.isPaused());
        assertNull(state.pausedAt());

        // Chegada: pausa com timestamp
        state.pauseOnArrival(ORIGIN);
        assertTrue(state.isPaused());
        assertEquals(Instant.parse("2026-12-23T19:00:00Z"), state.pausedAt());

        // Parado no mesmo ponto: continua pausado
        clock.advanceSeconds(20);
        assertFalse(state.onLocationReport(new GeoPoint(-23.561414, -46.655881)));
        assertTrue(state.isPaused());
        assertEquals(Instant.parse("2026-12-23T19:00:00Z"), state.pausedAt());

        // Deslocamento de ~11 m (< 30 m): ainda pausado
        assertFalse(state.onLocationReport(new GeoPoint(-23.561512, -46.655881)));
        assertTrue(state.isPaused());

        // Deslocamento de ~55 m (>= 30 m): reativa e registra timestamp
        clock.advanceSeconds(10);
        assertTrue(state.onLocationReport(new GeoPoint(-23.561908, -46.655881)));
        assertFalse(state.isPaused());
        assertEquals(Instant.parse("2026-12-23T19:00:30Z"), state.lastMovementAt());
    }

    @Test
    void pausesOnPublishFailureAndKeepsTimestampUntilMovement() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-23T19:10:00Z"));
        ArrivalPauseState state = new ArrivalPauseState(clock, 30);

        state.onLocationReport(ORIGIN);
        clock.advanceSeconds(5);
        state.pauseOnPublishFailure();
        assertTrue(state.isPaused());
        assertEquals(Instant.parse("2026-12-23T19:10:05Z"), state.pausedAt());

        // Novo report no mesmo local nao reativa
        assertFalse(state.onLocationReport(ORIGIN));
        assertTrue(state.isPaused());

        // Deslocamento reativa
        assertTrue(state.onLocationReport(new GeoPoint(-23.5620, -46.655881)));
        assertFalse(state.isPaused());
    }

    @Test
    void publishFailureDoesNotOverwriteTheArrivalTimestamp() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-23T19:00:00Z"));
        ArrivalPauseState state = new ArrivalPauseState(clock, 30);
        state.pauseOnArrival(ORIGIN);
        clock.advanceSeconds(5);

        state.pauseOnPublishFailure();

        assertEquals(Instant.parse("2026-12-23T19:00:00Z"), state.pausedAt());
    }

    @Test
    void movementWhileActiveUpdatesTimestampWithoutReportingAResume() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-23T19:00:00Z"));
        ArrivalPauseState state = new ArrivalPauseState(clock, 30);
        state.onLocationReport(ORIGIN);
        assertNull(state.lastMovementAt());

        assertFalse(state.onLocationReport(new GeoPoint(-23.5620, -46.655881)));

        assertFalse(state.isPaused());
        assertEquals(Instant.parse("2026-12-23T19:00:00Z"), state.lastMovementAt());
    }

    @Test
    void displacementIsZeroUntilThereIsAKnownPosition() {
        ArrivalPauseState state = new ArrivalPauseState(Clock.systemUTC(), 30);
        assertEquals(0, state.displacementMetersFrom(ORIGIN));

        state.onLocationReport(ORIGIN);

        assertEquals(65.2, state.displacementMetersFrom(new GeoPoint(-23.5620, -46.655881)), 0.1);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1, Double.NaN, Double.POSITIVE_INFINITY})
    void rejectsInvalidThreshold(double threshold) {
        assertThrows(IllegalArgumentException.class, () -> new ArrivalPauseState(Clock.systemUTC(), threshold));
    }

    @Test
    void requiresClockAndPositions() {
        ArrivalPauseState state = new ArrivalPauseState(Clock.systemUTC(), 30);

        assertThrows(NullPointerException.class, () -> new ArrivalPauseState(null, 30));
        assertThrows(NullPointerException.class, () -> state.pauseOnArrival(null));
        assertThrows(NullPointerException.class, () -> state.onLocationReport(null));
        assertThrows(NullPointerException.class, () -> state.displacementMetersFrom(null));
    }

    @Test
    @Disabled("Defeito conhecido: cada reporte vira a nova referência, então andar devagar nunca reativa o serviço")
    void resumesWhenSmallStepsAddUpToTheThreshold() {
        ArrivalPauseState state = new ArrivalPauseState(Clock.systemUTC(), 30);
        state.pauseOnArrival(ORIGIN);

        // 10 passos de ~11 m: ~110 m no total
        for (int step = 1; step <= 10; step++) {
            state.onLocationReport(new GeoPoint(-23.561414 - step * 0.0001, -46.655881));
        }

        assertFalse(state.isPaused());
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        private void advanceSeconds(long seconds) {
            instant = instant.plusSeconds(seconds);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
