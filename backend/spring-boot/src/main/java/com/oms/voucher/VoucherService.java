package com.oms.voucher;

import com.oms.basket.Basket;
import com.oms.basket.BasketRepository;
import com.oms.common.ConflictException;
import com.oms.order.Cart;
import com.oms.order.CartRepository;
import com.oms.order.Order;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductService;
import com.oms.product.ProductStockEvent;
import com.oms.product.ProductStockEventRepository;
import com.oms.product.ProductVariant;
import com.oms.product.ProductVariantRepository;
import com.oms.product.StockEventSource;
import com.oms.voucher.dto.VoucherApplicationResponse;
import com.oms.voucher.dto.VoucherRequest;
import com.oms.voucher.dto.VoucherResponse;
import com.oms.voucher.dto.VoucherUpdateRequest;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VoucherService {

    private final VoucherRepository voucherRepository;
    private final VoucherApplicationRepository voucherApplicationRepository;
    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductService productService;
    private final CartRepository cartRepository;
    private final ProductStockEventRepository productStockEventRepository;

    public VoucherService(VoucherRepository voucherRepository,
                          VoucherApplicationRepository voucherApplicationRepository,
                          BasketRepository basketRepository,
                          ProductRepository productRepository,
                          ProductVariantRepository productVariantRepository,
                          ProductService productService,
                          CartRepository cartRepository,
                          ProductStockEventRepository productStockEventRepository) {
        this.voucherRepository = voucherRepository;
        this.voucherApplicationRepository = voucherApplicationRepository;
        this.basketRepository = basketRepository;
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.productService = productService;
        this.cartRepository = cartRepository;
        this.productStockEventRepository = productStockEventRepository;
    }

    // -------------------------------------------------------------------------
    // 7.2 — create
    // -------------------------------------------------------------------------

    @Transactional
    public VoucherResponse create(VoucherRequest request) {
        if (voucherRepository.existsByCode(request.getCode()))
            throw new ConflictException("Voucher code already exists: " + request.getCode());

        if (request.getValidFrom() != null && request.getValidUntil() != null
                && request.getValidUntil().isBefore(request.getValidFrom()))
            throw new IllegalArgumentException("validUntil must not be before validFrom");

        if (request.getType() == VoucherType.DISCOUNT
                && request.getDiscountType() == DiscountType.PERCENTAGE
                && (request.getDiscountValue() == null
                    || request.getDiscountValue() < 1
                    || request.getDiscountValue() > 100))
            throw new IllegalArgumentException("PERCENTAGE discountValue must be between 1 and 100");

        if (request.getType() == VoucherType.FREE_PRODUCT
                && (request.getFreeProductQuantity() == null || request.getFreeProductQuantity() < 1))
            throw new IllegalArgumentException("freeProductQuantity must be at least 1");

        // Mutual exclusivity: exactly one of freeProductId or giftCategory must be set
        if (request.getType() == VoucherType.FREE_PRODUCT) {
            boolean hasProduct = request.getFreeProductId() != null;
            boolean hasCategory = request.getGiftCategory() != null;
            if (hasProduct && hasCategory)
                throw new IllegalArgumentException("Cannot set both freeProductId and giftCategory");
            if (!hasProduct && !hasCategory)
                throw new IllegalArgumentException("Must set either freeProductId or giftCategory for FREE_PRODUCT voucher");
        }

        if (request.getFreeProductId() != null
                && !productRepository.existsById(request.getFreeProductId()))
            throw new EntityNotFoundException("Product not found: " + request.getFreeProductId());

        if (request.getFreeVariantId() != null
                && !productVariantRepository.existsById(request.getFreeVariantId()))
            throw new EntityNotFoundException("Variant not found: " + request.getFreeVariantId());

        Voucher voucher = new Voucher();
        voucher.setCode(request.getCode());
        voucher.setType(request.getType());
        voucher.setStatus(VoucherStatus.ACTIVE);
        voucher.setValidFrom(request.getValidFrom());
        voucher.setValidUntil(request.getValidUntil());
        voucher.setDiscountType(request.getDiscountType());
        voucher.setDiscountValue(request.getDiscountValue());
        voucher.setFreeProductId(request.getFreeProductId());
        voucher.setFreeVariantId(request.getFreeVariantId());
        voucher.setFreeProductQuantity(request.getFreeProductQuantity());
        voucher.setGiftCategory(request.getGiftCategory());

        return toResponse(voucherRepository.save(voucher));
    }

    // -------------------------------------------------------------------------
    // 7.3 — findByCode, findAll, update, deactivate
    // -------------------------------------------------------------------------

    public VoucherResponse findByCode(String code) {
        Voucher voucher = voucherRepository.findByCode(code)
                .orElseThrow(() -> new EntityNotFoundException("Voucher not found: " + code));
        return toResponse(voucher);
    }

    public VoucherResponse findById(String id) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Voucher not found: " + id));
        return toResponse(voucher);
    }

    public List<VoucherResponse> findAll(String code, VoucherStatus status) {
        return voucherRepository.findAll(VoucherSpecification.withFilters(code, status)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public VoucherResponse update(String id, VoucherUpdateRequest request) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Voucher not found: " + id));

        if (request.getValidFrom() != null) voucher.setValidFrom(request.getValidFrom());
        if (request.getValidUntil() != null) voucher.setValidUntil(request.getValidUntil());
        if (request.getDiscountType() != null) voucher.setDiscountType(request.getDiscountType());
        if (request.getDiscountValue() != null) voucher.setDiscountValue(request.getDiscountValue());
        if (request.getFreeProductId() != null) voucher.setFreeProductId(request.getFreeProductId());
        if (request.getFreeVariantId() != null) voucher.setFreeVariantId(request.getFreeVariantId());
        if (request.getFreeProductQuantity() != null)
            voucher.setFreeProductQuantity(request.getFreeProductQuantity());
        if (request.getGiftCategory() != null) voucher.setGiftCategory(request.getGiftCategory());

        return toResponse(voucherRepository.save(voucher));
    }

    @Transactional
    public void deactivate(String id) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Voucher not found: " + id));
        voucher.setStatus(VoucherStatus.EXPIRED);
        voucherRepository.save(voucher);
    }

    // -------------------------------------------------------------------------
    // 7.4 — applyToBasketItem (routes to pre-selected or deferred logic)
    // -------------------------------------------------------------------------

    @Transactional
    public VoucherApplicationResponse applyToBasketItem(String basketItemId, String voucherCode) {
        return applyToBasketItem(basketItemId, voucherCode, null, null);
    }

    @Transactional
    public VoucherApplicationResponse applyToBasketItem(
            String basketItemId, String voucherCode,
            String selectedProductId, String selectedVariantId) {

        Basket basketItem = basketRepository.findById(basketItemId)
                .orElseThrow(() -> new EntityNotFoundException("Basket item not found: " + basketItemId));

        if (basketItem.getVoucherApplicationId() != null)
            throw new ConflictException("Basket item already has a voucher applied");

        Voucher voucher = voucherRepository.findByCode(voucherCode)
                .orElseThrow(() -> new EntityNotFoundException("Voucher not found: " + voucherCode));

        if (voucher.getStatus() == VoucherStatus.EXPIRED)
            throw new IllegalStateException("Voucher has been deactivated: " + voucherCode);
        LocalDate today = LocalDate.now();
        if (voucher.getValidFrom() != null && today.isBefore(voucher.getValidFrom()))
            throw new IllegalStateException("Voucher is not yet valid");
        if (voucher.getValidUntil() != null && today.isAfter(voucher.getValidUntil()))
            throw new IllegalStateException("Voucher has expired");

        if (voucher.getType() == VoucherType.FREE_PRODUCT && isDeferredGiftVoucher(voucher)) {
            return applyDeferredGiftVoucher(basketItem, voucher, selectedProductId, selectedVariantId);
        } else {
            return applyPreSelectedVoucher(basketItem, voucher);
        }
    }

    /** Returns true if this is a deferred gift voucher (giftCategory set, freeProductId null). */
    public boolean isDeferredGiftVoucher(Voucher voucher) {
        return voucher.getType() == VoucherType.FREE_PRODUCT
                && voucher.getGiftCategory() != null
                && voucher.getFreeProductId() == null;
    }

    // -------------------------------------------------------------------------
    // Deferred gift application
    // -------------------------------------------------------------------------

    private VoucherApplicationResponse applyDeferredGiftVoucher(
            Basket basketItem, Voucher voucher,
            String selectedProductId, String selectedVariantId) {

        // Validate product selection
        if (selectedProductId == null)
            throw new IllegalArgumentException("Please select a product for this deferred gift voucher");

        Product product = productRepository.findById(selectedProductId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + selectedProductId));

        // Validate product type matches giftCategory
        com.oms.product.ProductType expectedType = voucher.getGiftCategory() == GiftCategory.CONTACT_LENS
                ? com.oms.product.ProductType.CONTACT_LENS
                : com.oms.product.ProductType.ACCESSORIES;
        if (product.getType() != expectedType)
            throw new IllegalArgumentException(
                    "The selected product type does not match this voucher (expected " + expectedType + ")");

        VoucherApplication va = new VoucherApplication();
        va.setVoucherCode(voucher.getCode());
        va.setVoucherType(voucher.getType());
        va.setFreeProductQuantity(voucher.getFreeProductQuantity());
        va.setAppliedAt(LocalDateTime.now());
        va.setBasketItemId(basketItem.getId());

        if (voucher.getGiftCategory() == GiftCategory.CONTACT_LENS) {
            // Variant required
            if (selectedVariantId == null)
                throw new IllegalArgumentException("Please select a power variant for this contact lens gift");

            ProductVariant variant = productVariantRepository.findByIdForUpdate(selectedVariantId)
                    .orElseThrow(() -> new EntityNotFoundException("Variant not found: " + selectedVariantId));

            if (!variant.getProductId().equals(selectedProductId))
                throw new IllegalArgumentException("Variant does not belong to the selected product");

            if (variant.getQuantity() < voucher.getFreeProductQuantity())
                throw new IllegalStateException("The selected product is out of stock");

            variant.setQuantity(variant.getQuantity() - voucher.getFreeProductQuantity());
            productVariantRepository.save(variant);
            productService.syncTotalQuantity(product);

            va.setFreeProductId(selectedProductId);
            va.setFreeVariantId(selectedVariantId);
            voucherApplicationRepository.save(va);

            productStockEventRepository.save(new ProductStockEvent(
                    selectedProductId, selectedVariantId,
                    -voucher.getFreeProductQuantity(),
                    StockEventSource.VOUCHER_DEDUCTION, va.getId()));

        } else {
            // ACCESSORIES — decrement totalQuantity directly
            if (product.getTotalQuantity() < voucher.getFreeProductQuantity())
                throw new IllegalStateException("The selected product is out of stock");

            product.setTotalQuantity(product.getTotalQuantity() - voucher.getFreeProductQuantity());
            productRepository.save(product);

            va.setFreeProductId(selectedProductId);
            voucherApplicationRepository.save(va);

            productStockEventRepository.save(new ProductStockEvent(
                    selectedProductId, null,
                    -voucher.getFreeProductQuantity(),
                    StockEventSource.VOUCHER_DEDUCTION, va.getId()));
        }

        basketItem.setVoucherApplicationId(va.getId());
        basketRepository.save(basketItem);

        // Add free product as a new basket item (price = 0)
        Basket freeItem = new Basket();
        freeItem.setUserId(basketItem.getUserId());
        freeItem.setProductId(selectedProductId);
        if (selectedVariantId != null) freeItem.setVariantId(selectedVariantId);
        freeItem.setQuantity(voucher.getFreeProductQuantity());
        freeItem.setPrice(0);
        freeItem = basketRepository.save(freeItem);

        va.setFreeBasketItemId(freeItem.getId());
        voucherApplicationRepository.save(va);

        return toApplicationResponse(va);
    }

    // -------------------------------------------------------------------------
    // Pre-selected gift / discount application (existing logic, unchanged)
    // -------------------------------------------------------------------------

    private VoucherApplicationResponse applyPreSelectedVoucher(Basket basketItem, Voucher voucher) {
        VoucherApplication va = new VoucherApplication();
        va.setVoucherCode(voucher.getCode());
        va.setVoucherType(voucher.getType());
        va.setDiscountType(voucher.getDiscountType());
        va.setDiscountValue(voucher.getDiscountValue());
        va.setFreeProductId(voucher.getFreeProductId());
        va.setFreeVariantId(voucher.getFreeVariantId());
        va.setFreeProductQuantity(voucher.getFreeProductQuantity());
        va.setAppliedAt(LocalDateTime.now());
        va.setBasketItemId(basketItem.getId());

        if (voucher.getType() == VoucherType.DISCOUNT) {
            int price = basketItem.getPrice();
            int discountAmount;
            if (voucher.getDiscountType() == DiscountType.FIXED) {
                discountAmount = Math.min(price, voucher.getDiscountValue());
            } else { // PERCENTAGE
                discountAmount = (int) Math.floor((double) price * voucher.getDiscountValue() / 100);
            }
            va.setDiscountAmount(discountAmount);
            voucherApplicationRepository.save(va);
            basketItem.setPrice(price - discountAmount);
            basketItem.setVoucherApplicationId(va.getId());
            basketRepository.save(basketItem);

        } else { // FREE_PRODUCT (pre-selected)
            if (voucher.getFreeVariantId() != null) {
                ProductVariant variant = productVariantRepository.findById(voucher.getFreeVariantId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Variant not found: " + voucher.getFreeVariantId()));
                if (variant.getQuantity() < voucher.getFreeProductQuantity())
                    throw new IllegalStateException("Insufficient stock for free product");
                variant.setQuantity(variant.getQuantity() - voucher.getFreeProductQuantity());
                productVariantRepository.save(variant);
                Product product = productRepository.findById(voucher.getFreeProductId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Product not found: " + voucher.getFreeProductId()));
                productService.syncTotalQuantity(product);

                voucherApplicationRepository.save(va);
                productStockEventRepository.save(new ProductStockEvent(
                        voucher.getFreeProductId(),
                        voucher.getFreeVariantId(),
                        -voucher.getFreeProductQuantity(),
                        StockEventSource.VOUCHER_DEDUCTION,
                        va.getId()));
            } else {
                // ACCESSORIES — decrement totalQuantity directly
                Product product = productRepository.findById(voucher.getFreeProductId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Product not found: " + voucher.getFreeProductId()));
                if (product.getTotalQuantity() < voucher.getFreeProductQuantity())
                    throw new IllegalStateException("Insufficient stock for free product");
                product.setTotalQuantity(product.getTotalQuantity() - voucher.getFreeProductQuantity());
                productRepository.save(product);

                voucherApplicationRepository.save(va);
                productStockEventRepository.save(new ProductStockEvent(
                        voucher.getFreeProductId(),
                        null,
                        -voucher.getFreeProductQuantity(),
                        StockEventSource.VOUCHER_DEDUCTION,
                        va.getId()));
            }

            basketItem.setVoucherApplicationId(va.getId());
            basketRepository.save(basketItem);

            // Add free product as a new basket item (price = 0)
            Basket freeItem = new Basket();
            freeItem.setUserId(basketItem.getUserId());
            freeItem.setProductId(voucher.getFreeProductId());
            if (voucher.getFreeVariantId() != null) {
                freeItem.setVariantId(voucher.getFreeVariantId());
            }
            freeItem.setQuantity(voucher.getFreeProductQuantity());
            freeItem.setPrice(0);
            freeItem = basketRepository.save(freeItem);

            // Link the free item back to the voucher application for precise identification
            va.setFreeBasketItemId(freeItem.getId());
            voucherApplicationRepository.save(va);
        }

        return toApplicationResponse(va);
    }

    // -------------------------------------------------------------------------
    // 7.5 — removeFromBasketItem
    // -------------------------------------------------------------------------

    @Transactional
    public void removeFromBasketItem(String basketItemId) {
        Basket basketItem = basketRepository.findById(basketItemId)
                .orElseThrow(() -> new EntityNotFoundException("Basket item not found: " + basketItemId));

        VoucherApplication va = basketItem.getVoucherApplicationId() != null
                ? voucherApplicationRepository.findById(basketItem.getVoucherApplicationId()).orElse(null)
                : null;
        if (va == null) return;

        if (va.getVoucherType() == VoucherType.DISCOUNT) {
            basketItem.setPrice(basketItem.getPrice() + va.getDiscountAmount());
        } else { // FREE_PRODUCT
            // Remove the free basket item — use freeBasketItemId for precision, fall back to search for old records
            if (va.getFreeBasketItemId() != null) {
                basketRepository.findById(va.getFreeBasketItemId())
                        .ifPresent(basketRepository::delete);
            } else {
                basketRepository.findByUserId(basketItem.getUserId()).stream()
                        .filter(b -> b.getPrice() == 0
                                && b.getVoucherApplicationId() == null
                                && b.getProductId().equals(va.getFreeProductId()))
                        .findFirst()
                        .ifPresent(basketRepository::delete);
            }

            // Restore inventory
            if (va.getFreeVariantId() != null) {
                productVariantRepository.findById(va.getFreeVariantId()).ifPresent(variant -> {
                    variant.setQuantity(variant.getQuantity() + va.getFreeProductQuantity());
                    productVariantRepository.save(variant);
                    productRepository.findById(va.getFreeProductId())
                            .ifPresent(productService::syncTotalQuantity);
                });
            } else {
                productRepository.findById(va.getFreeProductId()).ifPresent(product -> {
                    product.setTotalQuantity(product.getTotalQuantity() + va.getFreeProductQuantity());
                    productRepository.save(product);
                });
            }
        }

        basketItem.setVoucherApplicationId(null);
        basketRepository.save(basketItem);
        va.setBasketItemId(null);
        voucherApplicationRepository.save(va);
        voucherApplicationRepository.delete(va);
    }

    // -------------------------------------------------------------------------
    // 7.6 — reverseApplicationsForOrder (called by OrderService on cancellation)
    // -------------------------------------------------------------------------

    @Transactional
    public void reverseApplicationsForOrder(Order order) {
        List<VoucherApplication> applications =
                voucherApplicationRepository.findByCartItemOrderId(order.getId());

        for (VoucherApplication va : applications) {
            if (va.getReversedAt() != null) continue; // already reversed

            if (va.getVoucherType() == VoucherType.DISCOUNT) {
                Cart cartItem = va.getCartItemId() != null
                        ? cartRepository.findById(va.getCartItemId()).orElse(null)
                        : null;
                if (cartItem != null) {
                    cartItem.setPrice(cartItem.getPrice() + va.getDiscountAmount());
                    cartRepository.save(cartItem);
                }
            } else { // FREE_PRODUCT
                // Remove the free cart item (price=0, same product)
                if (va.getFreeProductId() != null) {
                    cartRepository.findFirstByOrderIdAndProductIdAndPrice(
                                    order.getId(), va.getFreeProductId(), 0)
                            .ifPresent(cartRepository::delete);
                }

                // Restore inventory from snapshot
                if (va.getFreeVariantId() != null) {
                    productVariantRepository.findById(va.getFreeVariantId()).ifPresent(variant -> {
                        variant.setQuantity(variant.getQuantity() + va.getFreeProductQuantity());
                        productVariantRepository.save(variant);
                        productRepository.findById(va.getFreeProductId())
                                .ifPresent(productService::syncTotalQuantity);
                    });
                    productStockEventRepository.save(new ProductStockEvent(
                            va.getFreeProductId(),
                            va.getFreeVariantId(),
                            va.getFreeProductQuantity(),
                            StockEventSource.VOUCHER_REVERSAL,
                            va.getId()));
                } else {
                    productRepository.findById(va.getFreeProductId()).ifPresent(product -> {
                        product.setTotalQuantity(
                                product.getTotalQuantity() + va.getFreeProductQuantity());
                        productRepository.save(product);
                    });
                    productStockEventRepository.save(new ProductStockEvent(
                            va.getFreeProductId(),
                            null,
                            va.getFreeProductQuantity(),
                            StockEventSource.VOUCHER_REVERSAL,
                            va.getId()));
                }
            }

            va.setReversedAt(LocalDateTime.now());
            voucherApplicationRepository.save(va);
        }
    }

    // -------------------------------------------------------------------------
    // 7.7 — history queries
    // -------------------------------------------------------------------------

    public List<VoucherApplicationResponse> findByOrderId(String orderId) {
        return voucherApplicationRepository.findByCartItemOrderId(orderId).stream()
                .map(this::toApplicationResponse)
                .toList();
    }

    public List<VoucherApplicationResponse> findByVoucherCode(String code) {
        return voucherApplicationRepository.findByVoucherCode(code).stream()
                .map(this::toApplicationResponse)
                .toList();
    }

    public List<VoucherApplicationResponse> findByVoucherId(String id) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Voucher not found: " + id));
        return voucherApplicationRepository.findByVoucherCode(voucher.getCode()).stream()
                .map(this::toApplicationResponse)
                .toList();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    public VoucherResponse toResponse(Voucher voucher) {
        VoucherResponse r = new VoucherResponse();
        r.setId(voucher.getId());
        r.setCode(voucher.getCode());
        r.setType(voucher.getType());
        r.setStatus(voucher.getStatus());
        r.setValidFrom(voucher.getValidFrom());
        r.setValidUntil(voucher.getValidUntil());
        r.setDiscountType(voucher.getDiscountType());
        r.setDiscountValue(voucher.getDiscountValue());
        r.setFreeProductId(voucher.getFreeProductId());
        r.setFreeVariantId(voucher.getFreeVariantId());
        r.setFreeProductQuantity(voucher.getFreeProductQuantity());
        r.setGiftCategory(voucher.getGiftCategory());

        // Compute human-readable labels
        if (voucher.getType() == VoucherType.DISCOUNT) {
            r.setVoucherTypeLabel("Discount");
        } else if (isDeferredGiftVoucher(voucher)) {
            r.setVoucherTypeLabel("Deferred Gift");
        } else {
            r.setVoucherTypeLabel("Pre-Selected Gift");
        }

        if (voucher.getGiftCategory() == GiftCategory.CONTACT_LENS) {
            r.setGiftCategoryLabel("Contact Lens");
        } else if (voucher.getGiftCategory() == GiftCategory.ACCESSORIES) {
            r.setGiftCategoryLabel("Accessories");
        }

        return r;
    }

    public VoucherApplicationResponse toApplicationResponse(VoucherApplication va) {
        VoucherApplicationResponse r = new VoucherApplicationResponse();
        r.setId(va.getId());
        r.setVoucherCode(va.getVoucherCode());
        r.setVoucherType(va.getVoucherType());
        r.setDiscountType(va.getDiscountType());
        r.setDiscountValue(va.getDiscountValue());
        r.setDiscountAmount(va.getDiscountAmount());
        r.setFreeProductId(va.getFreeProductId());
        r.setFreeVariantId(va.getFreeVariantId());
        r.setFreeProductQuantity(va.getFreeProductQuantity());
        r.setAppliedAt(va.getAppliedAt());
        r.setReversedAt(va.getReversedAt());
        return r;
    }
}
