package com.oms.loyalty;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PointTransactionRepository extends JpaRepository<PointTransaction, String> {

    Page<PointTransaction> findByCustomerIdOrderByCreatedAtDesc(String customerId, Pageable pageable);

    Optional<PointTransaction> findByOrderIdAndTypeAndStatus(String orderId, PointTransactionType type, PointTransactionStatus status);
}
