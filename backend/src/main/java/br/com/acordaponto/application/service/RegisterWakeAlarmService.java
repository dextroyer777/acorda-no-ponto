package br.com.acordaponto.application.service;

import br.com.acordaponto.application.port.in.RegisterWakeAlarmUseCase;
import br.com.acordaponto.application.port.out.WakeAlarmRegistration;
import br.com.acordaponto.domain.model.Geofence;
import br.com.acordaponto.domain.model.WakeAlarm;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;

@Service
public class RegisterWakeAlarmService implements RegisterWakeAlarmUseCase {

    private final WakeAlarmRegistration wakeAlarmRegistration;

    public RegisterWakeAlarmService(WakeAlarmRegistration wakeAlarmRegistration) {
        this.wakeAlarmRegistration = Objects.requireNonNull(wakeAlarmRegistration);
    }

    @Override
    public WakeAlarm register(UUID userId, Geofence geofence) {
        WakeAlarm alarm = new WakeAlarm(
                UUID.randomUUID(),
                Objects.requireNonNull(userId, "User id is required"),
                Objects.requireNonNull(geofence, "Geofence is required"),
                WakeAlarm.Status.ACTIVE);
        return wakeAlarmRegistration.save(alarm);
    }
}
