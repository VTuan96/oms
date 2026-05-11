package com.oms.order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderStatusEventRepository extends JpaRepository<OrderStatusEvent, String> {

    Page<OrderStatusEvent> findByOrderIdOrderByOccurredAtDesc(String orderId, Pageable pageable);
}
