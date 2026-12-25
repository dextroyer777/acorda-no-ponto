package br.com.acordaponto.adapter.out.messaging;

import br.com.acordaponto.application.port.out.PendingArrivalEvents;
import br.com.acordaponto.application.service.PublishRetryState;
import br.com.acordaponto.domain.event.AlarmArrived;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Component
public class KafkaArrivalPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaArrivalPublisher.class);

    private final PendingArrivalEvents pendingEvents;
    private final KafkaTemplate<Object, Object> kafkaTemplate;
    private final PublishRetryState retryState;
    private final String topic;

    public KafkaArrivalPublisher(
            PendingArrivalEvents pendingEvents,
            KafkaTemplate<Object, Object> kafkaTemplate,
            PublishRetryState retryState,
            @Value("${app.kafka.alarm-arrived-topic:alarm-arrived}") String topic) {
        this.pendingEvents = pendingEvents;
        this.kafkaTemplate = kafkaTemplate;
        this.retryState = retryState;
        this.topic = topic;
    }

    @Scheduled(fixedDelayString = "${app.outbox.publish-delay-ms:1000}")
    public void publishPending() {
        if (!retryState.canPublish()) {
            return;
        }
        List<AlarmArrived> events = pendingEvents.findPending(50);
        for (AlarmArrived event : events) {
            try {
                kafkaTemplate.send(topic, event.alarmId().toString(), event).get();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while publishing alarm event", exception);
            } catch (ExecutionException | RuntimeException exception) {
                retryState.onFailure();
                log.warn("Falha ao enviar o evento do alarme {} ({}). Nova tentativa a partir de {}.",
                        event.alarmId(),
                        exception.getMessage(),
                        retryState.snapshot().retryAt());
                return;
            }
            retryState.onSuccess();
            pendingEvents.markPublished(event.alarmId(), Instant.now());
        }
    }
}
