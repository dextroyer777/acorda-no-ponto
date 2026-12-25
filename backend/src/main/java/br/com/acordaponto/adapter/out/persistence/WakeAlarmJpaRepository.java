package br.com.acordaponto.adapter.out.persistence;

import br.com.acordaponto.domain.model.WakeAlarm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WakeAlarmJpaRepository extends JpaRepository<WakeAlarmJpaEntity, String> {

    List<WakeAlarmJpaEntity> findAllByUserIdAndStatusOrderByIdAsc(
            String userId,
            WakeAlarm.Status status);

    @Modifying
    @Query("""
            update WakeAlarmJpaEntity alarm
            set alarm.status = :triggered
            where alarm.id = :alarmId and alarm.status = :active
            """)
    int triggerIfActive(
            @Param("alarmId") String alarmId,
            @Param("active") WakeAlarm.Status active,
            @Param("triggered") WakeAlarm.Status triggered);
}
