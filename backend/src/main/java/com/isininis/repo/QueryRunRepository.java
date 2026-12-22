package com.isininis.repo;

import com.isininis.domain.Enums;
import com.isininis.domain.QueryRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface QueryRunRepository extends JpaRepository<QueryRun, Long> {
    Optional<QueryRun> findTopByProfileIdOrderByIdDesc(Long profileId);

    Optional<QueryRun> findTopByProfileIdAndStatusOrderByIdDesc(Long profileId, Enums.QueryStatus status);

    @Modifying
    @Query("delete from QueryRun r where r.profileId = :profileId")
    void deleteByProfileId(Long profileId);
}
