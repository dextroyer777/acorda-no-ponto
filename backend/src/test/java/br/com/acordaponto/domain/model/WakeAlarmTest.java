package br.com.acordaponto.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WakeAlarmTest {

    private static final UUID ID = UUID.randomUUID();
    private static final UUID USER = UUID.randomUUID();
    private static final GeoPoint CENTER = new GeoPoint(-23.561414, -46.655881);
    private static final GeoPoint FAR = new GeoPoint(-23.57, -46.655881);
    private static final Geofence GEOFENCE = new Geofence("Casa", CENTER, 200);

    @Test
    void activeAlarmIsReachedInsideTheGeofence() {
        WakeAlarm alarm = new WakeAlarm(ID, USER, GEOFENCE, WakeAlarm.Status.ACTIVE);

        assertTrue(alarm.isActive());
        assertTrue(alarm.isReachedBy(CENTER));
        assertFalse(alarm.isReachedBy(FAR));
    }

    @ParameterizedTest
    @EnumSource(value = WakeAlarm.Status.class, names = "ACTIVE", mode = EnumSource.Mode.EXCLUDE)
    void inactiveAlarmIsNeverReached(WakeAlarm.Status status) {
        WakeAlarm alarm = new WakeAlarm(ID, USER, GEOFENCE, status);

        assertFalse(alarm.isActive());
        assertFalse(alarm.isReachedBy(CENTER));
    }

    @Test
    void requiresEveryField() {
        assertMessage("Alarm id is required", () -> new WakeAlarm(null, USER, GEOFENCE, WakeAlarm.Status.ACTIVE));
        assertMessage("User id is required", () -> new WakeAlarm(ID, null, GEOFENCE, WakeAlarm.Status.ACTIVE));
        assertMessage("Geofence is required", () -> new WakeAlarm(ID, USER, null, WakeAlarm.Status.ACTIVE));
        assertMessage("Alarm status is required", () -> new WakeAlarm(ID, USER, GEOFENCE, null));
    }

    private static void assertMessage(String expected, Runnable creation) {
        assertEquals(expected, assertThrows(NullPointerException.class, creation::run).getMessage());
    }
}
