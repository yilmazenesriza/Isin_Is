package com.isininis.repo;

import com.isininis.domain.JobMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JobMatchRepository extends JpaRepository<JobMatch, Long> {
    Optional<JobMatch> findByProfileIdAndJobId(Long profileId, Long jobId);

    Optional<JobMatch> findByIdAndProfileId(Long id, Long profileId);

    List<JobMatch> findByProfileId(Long profileId);

    List<JobMatch> findByJobId(Long jobId);

    long countByProfileId(Long profileId);

    @Query("select count(m) from JobMatch m where m.profile.id = :profileId and (m.job.deadline is null or m.job.deadline >= :today)")
    long countOpenByProfileId(@Param("profileId") Long profileId, @Param("today") LocalDate today);
}
