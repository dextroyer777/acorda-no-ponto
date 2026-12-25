package br.com.acordaponto.application.service;

import br.com.acordaponto.domain.model.GeoPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

/**
 * Estado do serviço de publicação de chegadas.
 *
 * <p>Ao chegar no destino (ou falhar a publicação), registra o timestamp {@code pausedAt}
 * e pausa o serviço para evitar chamadas repetidas. A reativação acontece somente quando
 * um novo relatório de localização indica deslocamento real do usuário.</p>
 */
@Component
public class ArrivalPauseState {

    public static final double DEFAULT_MOVEMENT_THRESHOLD_METERS = 30.0;

    private final Clock clock;
    private final double movementThresholdMeters;

    private boolean paused;
    private Instant pausedAt;
    private Instant lastMovementAt;
    private GeoPoint lastPosition;

    public ArrivalPauseState(
            Clock clock,
            @Value("${app.arrival.movement-threshold-meters:30}") double movementThresholdMeters) {
        this.clock = Objects.requireNonNull(clock);
        if (!Double.isFinite(movementThresholdMeters) || movementThresholdMeters <= 0) {
            throw new IllegalArgumentException("Movement threshold must be positive");
        }
        this.movementThresholdMeters = movementThresholdMeters;
    }

    /** Pausa o serviço no instante da chegada ao destino. */
    public synchronized void pauseOnArrival(GeoPoint position) {
        Objects.requireNonNull(position, "Arrival position is required");
        this.paused = true;
        this.pausedAt = Instant.now(clock);
        this.lastMovementAt = this.pausedAt;
        this.lastPosition = position;
    }

    /** Pausa o serviço quando a publicação falha, mantendo o timestamp da pausa. */
    public synchronized void pauseOnPublishFailure() {
        if (!paused) {
            this.paused = true;
            this.pausedAt = Instant.now(clock);
        }
    }

    /**
     * Registra uma nova posição e reativa o serviço apenas se houve deslocamento
     * desde a última posição conhecida.
     *
     * @return {@code true} se o serviço saiu do estado pausado nesta chamada
     */
    public synchronized boolean onLocationReport(GeoPoint position) {
        Objects.requireNonNull(position, "Position is required");
        Instant now = Instant.now(clock);
        double displacement = displacementMetersFrom(position);

        if (displacement >= movementThresholdMeters) {
            lastMovementAt = now;
        }
        boolean resumed = false;
        if (paused && displacement >= movementThresholdMeters) {
            paused = false;
            resumed = true;
        }
        lastPosition = position;
        return resumed;
    }

    public synchronized double displacementMetersFrom(GeoPoint position) {
        Objects.requireNonNull(position, "Position is required");
        return lastPosition == null ? 0.0 : lastPosition.distanceMetersTo(position);
    }

    public synchronized boolean isPaused() {
        return paused;
    }

    public synchronized Instant pausedAt() {
        return pausedAt;
    }

    public synchronized Instant lastMovementAt() {
        return lastMovementAt;
    }

    public synchronized double movementThresholdMeters() {
        return movementThresholdMeters;
    }
}
