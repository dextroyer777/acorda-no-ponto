package br.com.acordaponto.application.service;

import br.com.acordaponto.application.port.out.ActiveWakeAlarmQuery;
import br.com.acordaponto.domain.model.GeoPoint;
import br.com.acordaponto.domain.model.Geofence;
import br.com.acordaponto.domain.model.WakeAlarm;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListActiveWakeAlarmsServiceTest {

    private final ActiveWakeAlarmQuery query = mock(ActiveWakeAlarmQuery.class);
    private final ListActiveWakeAlarmsService service = new ListActiveWakeAlarmsService(query);

    @Test
    void returnsTheAlarmsOfTheUser() {
        UUID user = UUID.randomUUID();
        WakeAlarm alarm = new WakeAlarm(
                UUID.randomUUID(),
                user,
                new Geofence("Casa", new GeoPoint(0, 0), 100),
                WakeAlarm.Status.ACTIVE);
        when(query.findActiveByUserId(user)).thenReturn(List.of(alarm));

        assertEquals(List.of(alarm), service.list(user));
    }

    @Test
    void requiresUserAndQuery() {
        assertThrows(NullPointerException.class, () -> service.list(null));
        assertThrows(NullPointerException.class, () -> new ListActiveWakeAlarmsService(null));
    }
}
