package br.com.acordaponto.application.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Espera entre tentativas de publicação quando o broker falha.
 *
 * <p>A espera dobra a cada falha seguida, até o teto, e zera no primeiro envio que der certo.
 * Só depende do relógio: nem chegada nem deslocamento de usuário pausam ou retomam o envio.</p>
 */
@Component
public class PublishRetryState {

    private final Clock clock;
    private final Duration initialDelay;
    private final Duration maxDelay;

    private Duration delay;
    private Instant pausedAt;
    private Instant retryAt;

    public PublishRetryState(
            Clock clock,
            @Value("${app.outbox.retry-initial-delay:1s}") Duration initialDelay,
            @Value("${app.outbox.retry-max-delay:60s}") Duration maxDelay) {
        this.clock = Objects.requireNonNull(clock);
        if (!initialDelay.isPositive() || maxDelay.compareTo(initialDelay) < 0) {
            throw new IllegalArgumentException("Retry delays must be positive and max must not be below initial");
        }
        this.initialDelay = initialDelay;
        this.maxDelay = maxDelay;
    }

    public synchronized boolean canPublish() {
        return retryAt == null || !clock.instant().isBefore(retryAt);
    }

    /** Agenda a próxima tentativa; {@code pausedAt} guarda a primeira falha da sequência. */
    public synchronized void onFailure() {
        Instant now = clock.instant();
        if (pausedAt == null) {
            pausedAt = now;
            delay = initialDelay;
        } else {
            Duration doubled = delay.multipliedBy(2);
            delay = doubled.compareTo(maxDelay) > 0 ? maxDelay : doubled;
        }
        retryAt = now.plus(delay);
    }

    public synchronized void onSuccess() {
        delay = null;
        pausedAt = null;
        retryAt = null;
    }

    public synchronized Snapshot snapshot() {
        return new Snapshot(pausedAt != null, pausedAt, retryAt);
    }

    public record Snapshot(boolean paused, Instant pausedAt, Instant retryAt) {
    }
}
