package br.com.acordaponto.application.port.in;

import br.com.acordaponto.domain.event.AlarmArrived;

import java.util.List;

public interface ReportLocationUseCase {

    List<AlarmArrived> report(ReportLocationCommand command);
}
