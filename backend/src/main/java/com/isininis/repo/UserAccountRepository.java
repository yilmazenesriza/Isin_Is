package com.isininis.repo;

import com.isininis.domain.UserAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmail(String email);

    /** Serializes writes that belong to one account. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserAccount u where u.id = :id")
    Optional<UserAccount> lockById(Long id);

    Optional<UserAccount> findByGoogleSubject(String googleSubject);

    boolean existsByEmail(String email);

    List<UserAccount> findBySubscriptionUntilAfter(Instant now);

    List<UserAccount> findByAdminTrue();
}
