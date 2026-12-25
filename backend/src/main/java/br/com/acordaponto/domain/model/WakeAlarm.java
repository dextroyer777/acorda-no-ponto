package br.com.acordaponto.domain.model;

import java.util.Objects;
import java.util.UUID;

public record WakeAlarm(UUID id, UUID userId, Geofence geofence, Status status) {

    public WakeAlarm {
        Objects.requireNonNull(id, "Alarm id is required");
        Objects.requireNonNull(userId, "User id is required");
        Objects.requireNonNull(geofence, "Geofence is required");
        Objects.requireNonNull(status, "Alarm status is required");
    }

    public boolean isActive() {
        return status == Status.ACTIVE;
    }

    public boolean isReachedBy(GeoPoint position) {
        return isActive() && geofence.contains(position);
    }

    public enum Status {
        ACTIVE,
        TRIGGERED,
        CANCELLED
    }
}
