package br.com.acordaponto.adapter.out.persistence;

import br.com.acordaponto.application.port.out.ArrivalOutbox;
import br.com.acordaponto.application.port.out.PendingArrivalEvents;
import br.com.acordaponto.domain.event.AlarmArrived;
import br.com.acordaponto.domain.model.WakeAlarm;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public class ArrivalOutboxPersistenceAdapter implements ArrivalOutbox, PendingArrivalEvents {

    private final WakeAlarmJpaRepository alarms;
    private final AlarmOutboxJpaRepository outbox;

    public ArrivalOutboxPersistenceAdapter(
            WakeAlarmJpaRepository alarms,
            AlarmOutboxJpaRepository outbox) {
        this.alarms = alarms;
        this.outbox = outbox;
    }

    @Override
    @Transactional
    public boolean recordIfAlarmIsActive(AlarmArrived event) {
        int updated = alarms.triggerIfActive(
                event.alarmId().toString(),
                WakeAlarm.Status.ACTIVE,
                WakeAlarm.Status.TRIGGERED);
        if (updated == 0) {
            return false;
        }
        outbox.save(new AlarmOutboxJpaEntity(event));
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlarmArrived> findPending(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }
        return outbox.findAllByPublishedAtIsNullOrderByOccurredAtAsc(PageRequest.of(0, limit))
                .stream()
                .map(AlarmOutboxJpaEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void markPublished(UUID alarmId, Instant publishedAt) {
        AlarmOutboxJpaEntity event = outbox.findById(alarmId.toString())
                .orElseThrow(() -> new IllegalArgumentException("Outbox event not found"));
        event.markPublished(publishedAt);
    }
}
