package com.isininis.repo;

import com.isininis.domain.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByUserId(Long userId);

    Optional<Profile> findByGuestToken(String guestToken);

    List<Profile> findByUserIsNullAndUpdatedAtBefore(java.time.Instant cutoff);

    @Query("select p from Profile p where p.user.id in :ids")
    List<Profile> findByUserIds(Collection<Long> ids);
}
