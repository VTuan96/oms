package com.oms.voucher;

import com.oms.basket.Basket;
import com.oms.basket.BasketRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Backfills freeBasketItemId on existing VoucherApplication records that are
 * still linked to a basket item but were created before the freeBasketItemId
 * column was added.
 */
@Component
public class VoucherApplicationMigration {

    private final VoucherApplicationRepository voucherApplicationRepository;
    private final BasketRepository basketRepository;

    public VoucherApplicationMigration(VoucherApplicationRepository voucherApplicationRepository,
                                       BasketRepository basketRepository) {
        this.voucherApplicationRepository = voucherApplicationRepository;
        this.basketRepository = basketRepository;
    }

    @PostConstruct
    @Transactional
    public void backfillFreeBasketItemIds() {
        List<VoucherApplication> needsBackfill = voucherApplicationRepository.findAll().stream()
                .filter(va -> va.getVoucherType() == VoucherType.FREE_PRODUCT
                        && va.getFreeProductId() != null
                        && va.getFreeBasketItemId() == null
                        && va.getBasketItemId() != null) // still active in basket
                .toList();

        for (VoucherApplication va : needsBackfill) {
            // Find the basket item that owns this voucher application to get userId
            basketRepository.findById(va.getBasketItemId()).ifPresent(ownerItem -> {
                // Find the matching free item: price=0, same productId, no voucherApplicationId
                basketRepository.findByUserId(ownerItem.getUserId()).stream()
                        .filter(b -> b.getPrice() == 0
                                && b.getVoucherApplicationId() == null
                                && b.getProductId().equals(va.getFreeProductId()))
                        .findFirst()
                        .ifPresent(freeItem -> {
                            va.setFreeBasketItemId(freeItem.getId());
                            voucherApplicationRepository.save(va);
                        });
            });
        }
    }
}
