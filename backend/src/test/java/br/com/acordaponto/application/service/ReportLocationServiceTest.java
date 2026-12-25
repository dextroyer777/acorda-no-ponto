package br.com.acordaponto.application.service;

import br.com.acordaponto.application.port.in.ReportLocationCommand;
import br.com.acordaponto.application.port.out.ActiveWakeAlarmQuery;
import br.com.acordaponto.application.port.out.ArrivalOutbox;
import br.com.acordaponto.domain.event.AlarmArrived;
import br.com.acordaponto.domain.model.GeoPoint;
import br.com.acordaponto.domain.model.Geofence;
import br.com.acordaponto.domain.model.WakeAlarm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportLocationServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-25T22:00:00Z");
    private static final UUID USER = UUID.randomUUID();
    private static final GeoPoint HOME = new GeoPoint(-23.561414, -46.655881);
    private static final GeoPoint FAR = new GeoPoint(-23.57, -46.655881);

    private final ActiveWakeAlarmQuery alarms = mock(ActiveWakeAlarmQuery.class);
    private final ArrivalOutbox outbox = mock(ArrivalOutbox.class);
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
    private final ArrivalPauseState pauseState = new ArrivalPauseState(clock, 30);
    private final ReportLocationService service = new ReportLocationService(alarms, outbox, pauseState, clock);

    @BeforeEach
    void outboxAcceptsEveryArrival() {
        when(outbox.recordIfAlarmIsActive(any())).thenReturn(true);
    }

    @Test
    void recordsArrivalAndPausesTheService() {
        WakeAlarm alarm = alarmAt("Casa", HOME);
        when(alarms.findActiveByUserId(USER)).thenReturn(List.of(alarm));

        List<AlarmArrived> arrivals = service.report(new ReportLocationCommand(USER, HOME));

        AlarmArrived expected = new AlarmArrived(alarm.id(), USER, "Casa", NOW);
        assertEquals(List.of(expected), arrivals);
        verify(outbox).recordIfAlarmIsActive(expected);
        assertTrue(pauseState.isPaused());
        assertEquals(NOW, pauseState.pausedAt());
    }

    @Test
    void farFromTheDestinationNothingHappens() {
        when(alarms.findActiveByUserId(USER)).thenReturn(List.of(alarmAt("Casa", HOME)));

        assertTrue(service.report(new ReportLocationCommand(USER, FAR)).isEmpty());

        verify(outbox, never()).recordIfAlarmIsActive(any());
        assertFalse(pauseState.isPaused());
    }

    @Test
    void withoutAlarmsNothingHappens() {
        when(alarms.findActiveByUserId(USER)).thenReturn(List.of());

        assertTrue(service.report(new ReportLocationCommand(USER, HOME)).isEmpty());
        assertFalse(pauseState.isPaused());
    }

    @Test
    void triggersOnlyTheAlarmsThatWereReached() {
        WakeAlarm home = alarmAt("Casa", HOME);
        WakeAlarm bakery = alarmAt("Padaria", new GeoPoint(-23.5615, -46.6559));
        when(alarms.findActiveByUserId(USER)).thenReturn(List.of(home, alarmAt("Trabalho", FAR), bakery));

        List<AlarmArrived> arrivals = service.report(new ReportLocationCommand(USER, HOME));

        assertEquals(List.of(home.id(), bakery.id()), arrivals.stream().map(AlarmArrived::alarmId).toList());
    }

    @Test
    void arrivalAlreadyRecordedByAnotherReportIsNotRepeated() {
        when(alarms.findActiveByUserId(USER)).thenReturn(List.of(alarmAt("Casa", HOME)));
        when(outbox.recordIfAlarmIsActive(any())).thenReturn(false);

        assertTrue(service.report(new ReportLocationCommand(USER, HOME)).isEmpty());
        assertFalse(pauseState.isPaused());
    }

    @Test
    void movingAwayResumesTheService() {
        pauseState.pauseOnArrival(HOME);
        when(alarms.findActiveByUserId(USER)).thenReturn(List.of());

        service.report(new ReportLocationCommand(USER, FAR));

        assertFalse(pauseState.isPaused());
    }

    @Test
    void returnedListCannotBeChanged() {
        when(alarms.findActiveByUserId(USER)).thenReturn(List.of(alarmAt("Casa", HOME)));

        List<AlarmArrived> arrivals = service.report(new ReportLocationCommand(USER, HOME));

        assertThrows(UnsupportedOperationException.class, arrivals::clear);
    }

    @Test
    void requiresCommandAndDependencies() {
        assertThrows(NullPointerException.class, () -> service.report(null));
        assertThrows(NullPointerException.class, () -> new ReportLocationService(null, outbox, pauseState, clock));
        assertThrows(NullPointerException.class, () -> new ReportLocationService(alarms, null, pauseState, clock));
        assertThrows(NullPointerException.class, () -> new ReportLocationService(alarms, outbox, null, clock));
        assertThrows(NullPointerException.class, () -> new ReportLocationService(alarms, outbox, pauseState, null));
    }

    private static WakeAlarm alarmAt(String name, GeoPoint center) {
        return new WakeAlarm(UUID.randomUUID(), USER, new Geofence(name, center, 200), WakeAlarm.Status.ACTIVE);
    }
}
