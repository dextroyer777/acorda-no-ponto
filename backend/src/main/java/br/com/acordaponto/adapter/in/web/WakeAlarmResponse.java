package br.com.acordaponto.adapter.in.web;

import br.com.acordaponto.domain.model.WakeAlarm;

import java.util.UUID;

public record WakeAlarmResponse(
        UUID id,
        UUID userId,
        String name,
        double latitude,
        double longitude,
        double radiusMeters,
        WakeAlarm.Status status) {

    public static WakeAlarmResponse from(WakeAlarm alarm) {
        return new WakeAlarmResponse(
                alarm.id(),
                alarm.userId(),
                alarm.geofence().name(),
                alarm.geofence().center().latitude(),
                alarm.geofence().center().longitude(),
                alarm.geofence().radiusMeters(),
                alarm.status());
    }
}
