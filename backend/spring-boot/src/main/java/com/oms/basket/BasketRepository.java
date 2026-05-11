package com.oms.basket;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BasketRepository extends JpaRepository<Basket, String> {

    List<Basket> findByUserId(String userId);

    void deleteByUserId(String userId);

    boolean existsByVariantId(String variantId);
}
