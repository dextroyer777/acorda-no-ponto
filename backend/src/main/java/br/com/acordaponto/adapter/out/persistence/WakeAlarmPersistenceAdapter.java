package br.com.acordaponto.adapter.out.persistence;

import br.com.acordaponto.application.port.out.ActiveWakeAlarmQuery;
import br.com.acordaponto.application.port.out.WakeAlarmRegistration;
import br.com.acordaponto.domain.model.WakeAlarm;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class WakeAlarmPersistenceAdapter implements ActiveWakeAlarmQuery, WakeAlarmRegistration {

    private final WakeAlarmJpaRepository repository;

    public WakeAlarmPersistenceAdapter(WakeAlarmJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<WakeAlarm> findActiveByUserId(UUID userId) {
        return repository.findAllByUserIdAndStatusOrderByIdAsc(
                        userId.toString(),
                        WakeAlarm.Status.ACTIVE)
                .stream()
                .map(WakeAlarmJpaEntity::toDomain)
                .toList();
    }

    @Override
    public WakeAlarm save(WakeAlarm alarm) {
        return repository.save(WakeAlarmJpaEntity.fromDomain(alarm)).toDomain();
    }
}
