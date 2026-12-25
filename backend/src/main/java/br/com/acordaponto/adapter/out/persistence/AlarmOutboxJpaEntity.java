package br.com.acordaponto.adapter.out.persistence;

import br.com.acordaponto.domain.event.AlarmArrived;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "alarm_outbox")
public class AlarmOutboxJpaEntity {

    @Id
    private String alarmId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String geofenceName;

    @Column(nullable = false)
    private Instant occurredAt;

    private Instant publishedAt;

    protected AlarmOutboxJpaEntity() {
    }

    AlarmOutboxJpaEntity(AlarmArrived event) {
        alarmId = event.alarmId().toString();
        userId = event.userId().toString();
        geofenceName = event.geofenceName();
        occurredAt = event.occurredAt();
    }

    AlarmArrived toDomain() {
        return new AlarmArrived(
                UUID.fromString(alarmId),
                UUID.fromString(userId),
                geofenceName,
                occurredAt);
    }

    void markPublished(Instant instant) {
        publishedAt = instant;
    }
}
