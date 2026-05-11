package com.oms.product;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, String>, JpaSpecificationExecutor<ProductVariant> {

    List<ProductVariant> findByProductId(String productId);

    boolean existsByProductIdAndPower(String productId, BigDecimal power);

    Optional<ProductVariant> findByProductIdAndPower(String productId, BigDecimal power);

    @Query(value = "SELECT * FROM product_variant WHERE product_id = :productId AND power = CAST(:power AS DECIMAL(4,2)) LIMIT 1",
           nativeQuery = true)
    Optional<ProductVariant> findByProductIdAndPowerNative(@Param("productId") String productId,
                                                            @Param("power") String power);

    @Modifying
    @Query(
        value = "INSERT INTO product_variant (id, product_id, power, quantity) VALUES (UUID(), :productId, :power, :quantity) " +
                "ON DUPLICATE KEY UPDATE quantity = quantity",
        nativeQuery = true)
    void insertIfNotExists(@Param("productId") String productId,
                           @Param("power") BigDecimal power,
                           @Param("quantity") int quantity);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM ProductVariant v WHERE v.id = :id")
    Optional<ProductVariant> findByIdForUpdate(@Param("id") String id);
}
