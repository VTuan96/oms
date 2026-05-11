package com.oms.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, String> {

    List<Cart> findByOrderId(String orderId);

    @Query("SELECT c FROM Cart c WHERE c.orderId = :orderId")
    List<Cart> findByOrderIdWithVouchers(@Param("orderId") String orderId);

    Optional<Cart> findFirstByOrderIdAndProductIdAndPrice(String orderId, String productId, int price);
}
