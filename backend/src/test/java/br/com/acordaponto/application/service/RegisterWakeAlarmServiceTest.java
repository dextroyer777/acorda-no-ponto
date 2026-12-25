package br.com.acordaponto.application.service;

import br.com.acordaponto.application.port.out.WakeAlarmRegistration;
import br.com.acordaponto.domain.model.GeoPoint;
import br.com.acordaponto.domain.model.Geofence;
import br.com.acordaponto.domain.model.WakeAlarm;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RegisterWakeAlarmServiceTest {

    private static final UUID USER = UUID.randomUUID();
    private static final Geofence GEOFENCE = new Geofence("Casa", new GeoPoint(-23.56, -46.65), 200);

    private final WakeAlarmRegistration registration = mock(WakeAlarmRegistration.class);
    private final RegisterWakeAlarmService service = new RegisterWakeAlarmService(registration);

    @Test
    void savesANewActiveAlarm() {
        when(registration.save(any())).thenAnswer(call -> call.getArgument(0));

        WakeAlarm alarm = service.register(USER, GEOFENCE);

        assertEquals(USER, alarm.userId());
        assertEquals(GEOFENCE, alarm.geofence());
        assertTrue(alarm.isActive());
        verify(registration).save(alarm);
    }

    @Test
    void givesEachAlarmItsOwnId() {
        when(registration.save(any())).thenAnswer(call -> call.getArgument(0));

        assertNotEquals(service.register(USER, GEOFENCE).id(), service.register(USER, GEOFENCE).id());
    }

    @Test
    void savesNothingWhenDataIsMissing() {
        assertThrows(NullPointerException.class, () -> service.register(null, GEOFENCE));
        assertThrows(NullPointerException.class, () -> service.register(USER, null));
        assertThrows(NullPointerException.class, () -> new RegisterWakeAlarmService(null));
        verifyNoInteractions(registration);
    }
}
