package com.oms.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductStockEventRepository extends JpaRepository<ProductStockEvent, String> {

    Page<ProductStockEvent> findByProductIdOrderByCreatedAtDesc(String productId, Pageable pageable);

    Page<ProductStockEvent> findByProductIdAndVariantIdOrderByCreatedAtDesc(String productId, String variantId, Pageable pageable);

    boolean existsBySourceReferenceIdAndSourceAndProductIdAndVariantId(
            String sourceReferenceId, StockEventSource source, String productId, String variantId);
}
