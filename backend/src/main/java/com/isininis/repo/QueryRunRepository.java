package com.isininis.repo;

import com.isininis.domain.QueryRun;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QueryRunRepository extends JpaRepository<QueryRun, Long> {
    Optional<QueryRun> findTopByProfileIdOrderByIdDesc(Long profileId);
}
