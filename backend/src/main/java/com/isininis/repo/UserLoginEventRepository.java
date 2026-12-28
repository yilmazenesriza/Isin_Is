package com.isininis.repo;

import com.isininis.domain.UserLoginEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserLoginEventRepository extends JpaRepository<UserLoginEvent, Long> {
    Optional<UserLoginEvent> findBySessionId(String sessionId);

    List<UserLoginEvent> findByLogoutAtIsNullAndLastSeenAtBefore(Instant cutoff);

    @Query("select e from UserLoginEvent e where e.user.id = :userId order by e.loginAt desc")
    List<UserLoginEvent> findRecent(Long userId, Pageable pageable);

    @Query("select e from UserLoginEvent e where e.user.id = :userId and e.logoutAt is null")
    List<UserLoginEvent> findOpen(Long userId);

    @Modifying
    @Query("delete from UserLoginEvent e where e.user.id = :userId")
    void deleteByUserId(Long userId);

    @Query("""
            select distinct e.user.id from UserLoginEvent e
            where e.logoutAt is null and e.lastSeenAt > :cutoff and e.user.id in :ids
            """)
    List<Long> findOnlineUserIds(Collection<Long> ids, Instant cutoff);
}
