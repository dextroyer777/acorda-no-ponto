package br.com.acordaponto.application.port.in;

import br.com.acordaponto.domain.model.Geofence;
import br.com.acordaponto.domain.model.WakeAlarm;

import java.util.UUID;

public interface RegisterWakeAlarmUseCase {

    WakeAlarm register(UUID userId, Geofence geofence);
}
