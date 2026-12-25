package br.com.acordaponto.application.service;

import br.com.acordaponto.application.port.in.ReportLocationCommand;
import br.com.acordaponto.application.port.in.ReportLocationUseCase;
import br.com.acordaponto.application.port.out.ActiveWakeAlarmQuery;
import br.com.acordaponto.application.port.out.ArrivalOutbox;
import br.com.acordaponto.domain.event.AlarmArrived;
import br.com.acordaponto.domain.model.WakeAlarm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class ReportLocationService implements ReportLocationUseCase {

    private static final Logger log = LoggerFactory.getLogger(ReportLocationService.class);

    private final ActiveWakeAlarmQuery activeWakeAlarmQuery;
    private final ArrivalOutbox arrivalOutbox;
    private final Clock clock;

    public ReportLocationService(
            ActiveWakeAlarmQuery activeWakeAlarmQuery,
            ArrivalOutbox arrivalOutbox,
            Clock clock) {
        this.activeWakeAlarmQuery = Objects.requireNonNull(activeWakeAlarmQuery);
        this.arrivalOutbox = Objects.requireNonNull(arrivalOutbox);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public List<AlarmArrived> report(ReportLocationCommand command) {
        Objects.requireNonNull(command, "Location report is required");

        List<AlarmArrived> recordedArrivals = new ArrayList<>();
        for (WakeAlarm alarm : activeWakeAlarmQuery.findActiveByUserId(command.userId())) {
            if (alarm.isReachedBy(command.position())) {
                AlarmArrived event = new AlarmArrived(
                        alarm.id(),
                        alarm.userId(),
                        alarm.geofence().name(),
                        Instant.now(clock));
                if (arrivalOutbox.recordIfAlarmIsActive(event)) {
                    recordedArrivals.add(event);
                }
            }
        }

        if (!recordedArrivals.isEmpty()) {
            log.info("Chegada confirmada: {} alarme(s) disparado(s)", recordedArrivals.size());
        }
        return List.copyOf(recordedArrivals);
    }
}
