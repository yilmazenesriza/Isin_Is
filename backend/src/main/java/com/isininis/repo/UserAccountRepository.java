package com.isininis.repo;

import com.isininis.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmail(String email);

    Optional<UserAccount> findByGoogleSubject(String googleSubject);

    boolean existsByEmail(String email);

    List<UserAccount> findBySubscriptionUntilAfter(Instant now);

    List<UserAccount> findByAdminTrue();
}
