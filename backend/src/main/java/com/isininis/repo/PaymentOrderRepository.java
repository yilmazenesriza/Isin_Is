package com.isininis.repo;

import com.isininis.domain.PaymentOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {
    Optional<PaymentOrder> findByMerchantOid(String merchantOid);

    void deleteByUserId(Long userId);
}
