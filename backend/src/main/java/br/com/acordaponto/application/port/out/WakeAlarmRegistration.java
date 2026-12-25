package br.com.acordaponto.application.port.out;

import br.com.acordaponto.domain.model.WakeAlarm;

public interface WakeAlarmRegistration {

    WakeAlarm save(WakeAlarm alarm);
}
