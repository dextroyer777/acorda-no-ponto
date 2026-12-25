package br.com.acordaponto.adapter.out.messaging;

import br.com.acordaponto.application.port.out.PendingArrivalEvents;
import br.com.acordaponto.application.service.PublishRetryState;
import br.com.acordaponto.domain.event.AlarmArrived;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class KafkaArrivalPublisherTest {

    private static final String TOPIC = "alarm-arrived";
    private static final Instant NOW = Instant.parse("2026-12-25T22:00:00Z");

    private final PendingArrivalEvents pending = mock(PendingArrivalEvents.class);
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<Object, Object> kafka = mock(KafkaTemplate.class);
    private final Clock clock = mock(Clock.class);
    private final PublishRetryState retryState =
            new PublishRetryState(clock, Duration.ofSeconds(1), Duration.ofSeconds(60));
    private final KafkaArrivalPublisher publisher = new KafkaArrivalPublisher(pending, kafka, retryState, TOPIC);

    @BeforeEach
    void startTheClock() {
        when(clock.instant()).thenReturn(NOW);
    }

    @AfterEach
    void clearInterruption() {
        Thread.interrupted();
    }

    @Test
    void sendsEachEventAndOnlyThenMarksItAsPublished() {
        AlarmArrived first = event();
        AlarmArrived second = event();
        when(pending.findPending(50)).thenReturn(List.of(first, second));
        sendSucceedsFor(first);
        sendSucceedsFor(second);

        publisher.publishPending();

        InOrder order = inOrder(kafka, pending);
        order.verify(kafka).send(TOPIC, first.alarmId().toString(), first);
        order.verify(pending).markPublished(eq(first.alarmId()), any(Instant.class));
        order.verify(kafka).send(TOPIC, second.alarmId().toString(), second);
        order.verify(pending).markPublished(eq(second.alarmId()), any(Instant.class));
        assertFalse(retryState.snapshot().paused());
    }

    @Test
    void withNothingPendingSendsNothing() {
        when(pending.findPending(50)).thenReturn(List.of());

        publisher.publishPending();

        verifyNoInteractions(kafka);
    }

    @Test
    void whileWaitingDoesNotEvenReadTheOutbox() {
        retryState.onFailure();

        publisher.publishPending();

        verify(pending, never()).findPending(anyInt());
        verifyNoInteractions(kafka);
    }

    @Test
    void triesAgainByItselfWhenTheWaitEnds() {
        AlarmArrived event = event();
        when(pending.findPending(50)).thenReturn(List.of(event));
        when(kafka.send(TOPIC, event.alarmId().toString(), event))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("sem broker")))
                .thenReturn(CompletableFuture.completedFuture(null));
        publisher.publishPending();
        verify(pending, never()).markPublished(any(), any());

        when(clock.instant()).thenReturn(NOW.plusSeconds(1));
        publisher.publishPending();

        verify(pending).markPublished(eq(event.alarmId()), any(Instant.class));
        assertFalse(retryState.snapshot().paused());
    }

    @Test
    void failedDeliveryPausesAndKeepsTheRemainingEventsPending() {
        AlarmArrived first = event();
        AlarmArrived second = event();
        when(pending.findPending(50)).thenReturn(List.of(first, second));
        when(kafka.send(TOPIC, first.alarmId().toString(), first))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("sem broker")));

        publisher.publishPending();

        assertTrue(retryState.snapshot().paused());
        verify(kafka, never()).send(TOPIC, second.alarmId().toString(), second);
        verify(pending, never()).markPublished(any(), any());
    }

    @Test
    void errorBeforeSendingAlsoPauses() {
        AlarmArrived event = event();
        when(pending.findPending(50)).thenReturn(List.of(event));
        when(kafka.send(TOPIC, event.alarmId().toString(), event)).thenThrow(new IllegalStateException("sem metadados"));

        publisher.publishPending();

        assertTrue(retryState.snapshot().paused());
        verify(pending, never()).markPublished(any(), any());
    }

    @Test
    void interruptionIsPropagatedAndTheThreadStaysInterrupted() {
        AlarmArrived event = event();
        when(pending.findPending(50)).thenReturn(List.of(event));
        when(kafka.send(TOPIC, event.alarmId().toString(), event)).thenReturn(new CompletableFuture<>());
        Thread.currentThread().interrupt();

        assertThrows(IllegalStateException.class, publisher::publishPending);

        assertTrue(Thread.currentThread().isInterrupted());
        verify(pending, never()).markPublished(any(), any());
    }

    @SuppressWarnings("unchecked")
    private void sendSucceedsFor(AlarmArrived event) {
        SendResult<Object, Object> result = mock(SendResult.class);
        when(kafka.send(TOPIC, event.alarmId().toString(), event))
                .thenReturn(CompletableFuture.completedFuture(result));
    }

    private static AlarmArrived event() {
        return new AlarmArrived(UUID.randomUUID(), UUID.randomUUID(), "Casa", Instant.parse("2026-12-25T22:00:00Z"));
    }
}
