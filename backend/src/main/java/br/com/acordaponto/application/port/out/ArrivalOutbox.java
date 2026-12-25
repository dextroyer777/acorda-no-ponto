package br.com.acordaponto.application.port.out;

import br.com.acordaponto.domain.event.AlarmArrived;

public interface ArrivalOutbox {

    boolean recordIfAlarmIsActive(AlarmArrived event);
}
