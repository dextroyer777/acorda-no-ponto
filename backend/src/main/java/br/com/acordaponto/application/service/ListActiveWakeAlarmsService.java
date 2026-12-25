package br.com.acordaponto.application.service;

import br.com.acordaponto.application.port.in.ListActiveWakeAlarmsUseCase;
import br.com.acordaponto.application.port.out.ActiveWakeAlarmQuery;
import br.com.acordaponto.domain.model.WakeAlarm;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class ListActiveWakeAlarmsService implements ListActiveWakeAlarmsUseCase {

    private final ActiveWakeAlarmQuery activeWakeAlarmQuery;

    public ListActiveWakeAlarmsService(ActiveWakeAlarmQuery activeWakeAlarmQuery) {
        this.activeWakeAlarmQuery = Objects.requireNonNull(activeWakeAlarmQuery);
    }

    @Override
    public List<WakeAlarm> list(UUID userId) {
        return activeWakeAlarmQuery.findActiveByUserId(
                Objects.requireNonNull(userId, "User id is required"));
    }
}
