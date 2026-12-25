package br.com.acordaponto.application.port.in;

import br.com.acordaponto.domain.model.WakeAlarm;

import java.util.List;
import java.util.UUID;

public interface ListActiveWakeAlarmsUseCase {

    List<WakeAlarm> list(UUID userId);
}
