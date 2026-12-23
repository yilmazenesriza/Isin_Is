package com.isininis.repo;

import com.isininis.domain.JobMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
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

    @Query("select m from JobMatch m join fetch m.job where m.profile.id = :profileId and m.createdAt > :after")
    List<JobMatch> findNewByProfileId(@Param("profileId") Long profileId, @Param("after") Instant after);

    @Query("select m from JobMatch m join fetch m.job where m.profile.id = :profileId order by m.createdAt desc")
    List<JobMatch> findRecentByProfileId(@Param("profileId") Long profileId);

    @Query("select m from JobMatch m join fetch m.job where m.profile.id = :profileId and m.job.deadline between :from and :to")
    List<JobMatch> findDeadlinesByProfileId(@Param("profileId") Long profileId, @Param("from") LocalDate from, @Param("to") LocalDate to);
}
