package br.com.acordaponto.application.port.out;

import br.com.acordaponto.domain.event.AlarmArrived;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PendingArrivalEvents {

    List<AlarmArrived> findPending(int limit);

    void markPublished(UUID alarmId, Instant publishedAt);
}
