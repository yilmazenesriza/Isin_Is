package com.isininis.repo;

import com.isininis.domain.Enums;
import com.isininis.domain.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {
    Optional<JobPosting> findBySourceAndExternalId(Enums.JobSource source, String externalId);

    List<JobPosting> findBySource(Enums.JobSource source);

    List<JobPosting> findByLastSeenAtAfter(Instant after);

    @Query("select j from JobPosting j where j.source = :source and j.externalId like '%#%'")
    List<JobPosting> findLegacyPositionSplits(@Param("source") Enums.JobSource source);
}
