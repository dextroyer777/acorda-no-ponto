package br.com.acordaponto.adapter.out.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlarmOutboxJpaRepository extends JpaRepository<AlarmOutboxJpaEntity, String> {

    List<AlarmOutboxJpaEntity> findAllByPublishedAtIsNullOrderByOccurredAtAsc(Pageable pageable);
}
