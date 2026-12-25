package br.com.acordaponto.adapter.out.persistence;

import br.com.acordaponto.domain.event.AlarmArrived;
import br.com.acordaponto.domain.model.GeoPoint;
import br.com.acordaponto.domain.model.Geofence;
import br.com.acordaponto.domain.model.WakeAlarm;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Roda no SQLite de verdade, em memória: a troca atômica de status vive na consulta, não no Java. */
@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:sqlite::memory:",
        "spring.datasource.hikari.maximum-pool-size=1",
        "spring.jpa.hibernate.ddl-auto=create"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({WakeAlarmPersistenceAdapter.class, ArrivalOutboxPersistenceAdapter.class})
class PersistenceAdaptersTest {

    private static final UUID USER = UUID.randomUUID();
    private static final Instant TEN = Instant.parse("2026-12-25T22:00:00Z");

    @Autowired
    private WakeAlarmPersistenceAdapter alarms;
    @Autowired
    private ArrivalOutboxPersistenceAdapter outbox;
    @Autowired
    private WakeAlarmJpaRepository alarmRows;
    @Autowired
    private EntityManager entityManager;

    @Test
    void savedAlarmComesBackComplete() {
        WakeAlarm alarm = alarm(USER, WakeAlarm.Status.ACTIVE);

        assertEquals(alarm, alarms.save(alarm));
        flushAndClear();

        assertEquals(List.of(alarm), alarms.findActiveByUserId(USER));
    }

    @Test
    void listsOnlyActiveAlarmsOfTheUser() {
        WakeAlarm mine = alarms.save(alarm(USER, WakeAlarm.Status.ACTIVE));
        alarms.save(alarm(USER, WakeAlarm.Status.TRIGGERED));
        alarms.save(alarm(USER, WakeAlarm.Status.CANCELLED));
        alarms.save(alarm(UUID.randomUUID(), WakeAlarm.Status.ACTIVE));
        flushAndClear();

        assertEquals(List.of(mine), alarms.findActiveByUserId(USER));
    }

    @Test
    void arrivalTriggersTheAlarmAndCreatesOnePendingEvent() {
        WakeAlarm alarm = alarms.save(alarm(USER, WakeAlarm.Status.ACTIVE));
        flushAndClear();
        AlarmArrived event = arrivalOf(alarm, TEN);

        assertTrue(outbox.recordIfAlarmIsActive(event));
        flushAndClear();

        WakeAlarmJpaEntity row = alarmRows.findById(alarm.id().toString()).orElseThrow();
        assertEquals(alarm.id().toString(), row.getId());
        assertEquals(USER.toString(), row.getUserId());
        assertEquals(WakeAlarm.Status.TRIGGERED, row.getStatus());
        assertEquals(List.of(event), outbox.findPending(50));
    }

    @Test
    void sameArrivalIsNotRecordedTwice() {
        WakeAlarm alarm = alarms.save(alarm(USER, WakeAlarm.Status.ACTIVE));
        flushAndClear();
        outbox.recordIfAlarmIsActive(arrivalOf(alarm, TEN));
        flushAndClear();

        assertFalse(outbox.recordIfAlarmIsActive(arrivalOf(alarm, TEN.plusSeconds(1))));
        flushAndClear();

        assertEquals(List.of(arrivalOf(alarm, TEN)), outbox.findPending(50));
    }

    @Test
    void unknownAlarmCreatesNoEvent() {
        assertFalse(outbox.recordIfAlarmIsActive(new AlarmArrived(UUID.randomUUID(), USER, "Casa", TEN)));
        assertTrue(outbox.findPending(50).isEmpty());
    }

    @Test
    void pendingEventsComeOldestFirstUpToTheLimit() {
        AlarmArrived late = recordArrival(TEN.plusSeconds(60));
        AlarmArrived early = recordArrival(TEN);
        AlarmArrived middle = recordArrival(TEN.plusSeconds(30));

        assertEquals(List.of(early, middle), outbox.findPending(2));
        assertEquals(List.of(early, middle, late), outbox.findPending(50));
    }

    @Test
    void publishedEventLeavesTheQueue() {
        AlarmArrived published = recordArrival(TEN);
        AlarmArrived waiting = recordArrival(TEN.plusSeconds(1));

        outbox.markPublished(published.alarmId(), TEN.plusSeconds(2));
        flushAndClear();

        assertEquals(List.of(waiting), outbox.findPending(50));
    }

    @Test
    void rejectsInvalidLimitAndUnknownEvent() {
        assertThrows(IllegalArgumentException.class, () -> outbox.findPending(0));
        assertThrows(IllegalArgumentException.class, () -> outbox.findPending(-1));
        assertThrows(IllegalArgumentException.class, () -> outbox.markPublished(UUID.randomUUID(), TEN));
    }

    private AlarmArrived recordArrival(Instant occurredAt) {
        WakeAlarm alarm = alarms.save(alarm(USER, WakeAlarm.Status.ACTIVE));
        flushAndClear();
        AlarmArrived event = arrivalOf(alarm, occurredAt);
        outbox.recordIfAlarmIsActive(event);
        flushAndClear();
        return event;
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private static AlarmArrived arrivalOf(WakeAlarm alarm, Instant occurredAt) {
        return new AlarmArrived(alarm.id(), alarm.userId(), alarm.geofence().name(), occurredAt);
    }

    private static WakeAlarm alarm(UUID user, WakeAlarm.Status status) {
        Geofence geofence = new Geofence("Casa", new GeoPoint(-23.561414, -46.655881), 200);
        return new WakeAlarm(UUID.randomUUID(), user, geofence, status);
    }
}
