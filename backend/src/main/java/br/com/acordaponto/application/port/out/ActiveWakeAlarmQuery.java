package br.com.acordaponto.application.port.out;

import br.com.acordaponto.domain.model.WakeAlarm;

import java.util.List;
import java.util.UUID;

public interface ActiveWakeAlarmQuery {

    List<WakeAlarm> findActiveByUserId(UUID userId);
}
