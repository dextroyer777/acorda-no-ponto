package br.com.acordaponto.domain.event;

import java.time.Instant;
import java.util.UUID;

public record AlarmArrived(
        UUID alarmId,
        UUID userId,
        String geofenceName,
        Instant occurredAt) {
}
