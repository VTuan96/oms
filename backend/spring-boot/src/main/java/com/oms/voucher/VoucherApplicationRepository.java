package com.oms.voucher;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VoucherApplicationRepository extends JpaRepository<VoucherApplication, String> {

    Optional<VoucherApplication> findByBasketItemId(String basketItemId);

    // Find all voucher applications for cart items belonging to a given order
    @Query("SELECT va FROM VoucherApplication va WHERE va.cartItemId IN " +
           "(SELECT c.id FROM Cart c WHERE c.orderId = :orderId)")
    List<VoucherApplication> findByCartItemOrderId(@Param("orderId") String orderId);

    List<VoucherApplication> findByVoucherCode(String code);
}
