package com.isininis.repo;

import com.isininis.domain.MerkeziPreferenceList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MerkeziPreferenceListRepository extends JpaRepository<MerkeziPreferenceList, Long> {
    Optional<MerkeziPreferenceList> findByUserIdAndCatalogCode(Long userId, String catalogCode);

    List<MerkeziPreferenceList> findByUserIdOrderByUpdatedAtDesc(Long userId);

    @Modifying
    @Query("delete from MerkeziPreferenceList l where l.user.id = :userId")
    void deleteByUserId(Long userId);
}
