package com.oms.order;

// NOTE: This test will not compile until AdminOrderRepairService (task 7.2) and
// RepairResultResponse (task 7.3) are implemented. The @Disabled annotation ensures
// it is skipped at runtime once those classes exist.
//
// Preservation Property Tests — Broken Order Repair (Phase 2)
//
// Property 2: Preservation — Repair Is Idempotent and Does Not Affect Non-Broken Orders
//
// EXPECTED OUTCOME BEFORE TASK 7 IMPLEMENTATION:
//   Test class is @Disabled (compiles but skipped once task 7 classes exist).
//   Before task 7 classes exist, this file will not compile — that is the expected
//   state confirming AdminOrderRepairService is not yet implemented.
//
// EXPECTED OUTCOME AFTER TASK 7 IMPLEMENTATION: Tests PASS
//   Confirms idempotency and no regressions for non-broken orders.
//
// Validates: Requirements 3.2, 3.4

import com.oms.customer.CustomerRepository;
import com.oms.order.dto.RepairResultResponse;
import com.oms.product.ProductRepository;
import com.oms.product.ProductStockEventRepository;
import com.oms.product.ProductVariantRepository;
import com.oms.product.StockEventSource;
import com.oms.voucher.VoucherApplication;
import com.oms.voucher.VoucherApplicationRepository;
import com.oms.voucher.VoucherType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Preservation Property Tests — Broken Order Repair (Phase 2)
 *
 * Property 2: Preservation — Repair Is Idempotent and Does Not Affect Non-Broken Orders
 *
 * EXPECTED OUTCOME BEFORE TASK 7 IMPLEMENTATION: Test class is @Disabled (compiles but skipped)
 * EXPECTED OUTCOME AFTER TASK 7 IMPLEMENTATION: Tests PASS (confirms idempotency and no regressions)
 *
 * Validates: Requirements 3.2, 3.4
 */
@ExtendWith(MockitoExtension.class)
class BrokenOrderRepairPreservationTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartRepository cartRepository;
    @Mock private VoucherApplicationRepository voucherApplicationRepository;
    @Mock private ProductStockEventRepository productStockEventRepository;
    @Mock private ProductRepository productRepository;
    @Mock private ProductVariantRepository productVariantRepository;
    @Mock private CustomerRepository customerRepository;

    @InjectMocks
    private AdminOrderRepairService adminOrderRepairService;

    // -------------------------------------------------------------------------
    // Shared test constants
    // -------------------------------------------------------------------------

    private static final String ORDER_ID    = "00000000-0000-0000-0000-000000000001";
    private static final String CUSTOMER_ID = "33333333-3333-3333-3333-333333333333";
    private static final String PRODUCT_ID  = "10101010-1010-1010-1010-101010101010";
    private static final String VARIANT_ID  = "77777777-7777-7777-7777-777777777777";
    private static final String CART_ID     = "cccccccc-cccc-cccc-cccc-cccccccccccc";
    private static final String VA_ID       = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order();
        order.setId(ORDER_ID);
        order.setCustomerId(CUSTOMER_ID);
        order.setStatus(OrderStatus.DRAFT);
        order.setTotalPrice(200);
        order.setTotalQuantity(1);
        order.setCreatedAt(LocalDateTime.now());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Cart buildCart(int price, String voucherApplicationId, String variantId) {
        Cart cart = new Cart();
        cart.setId(CART_ID);
        cart.setOrderId(ORDER_ID);
        cart.setCustomerId(CUSTOMER_ID);
        cart.setProductId(PRODUCT_ID);
        cart.setPrice(price);
        cart.setQuantity(1);
        cart.setVoucherApplicationId(voucherApplicationId);
        cart.setVariantId(variantId);
        cart.setCreatedAt(LocalDateTime.now());
        return cart;
    }

    private VoucherApplication buildVoucher(VoucherType type) {
        VoucherApplication va = new VoucherApplication();
        va.setId(VA_ID);
        va.setVoucherCode(type == VoucherType.DISCOUNT ? "FULL100" : "FREEGIFT");
        va.setVoucherType(type);
        va.setAppliedAt(LocalDateTime.now());
        va.setCartItemId(CART_ID);
        if (type == VoucherType.DISCOUNT) {
            va.setDiscountAmount(200);
        } else {
            va.setFreeProductId(PRODUCT_ID);
            va.setFreeProductQuantity(1);
        }
        return va;
    }

    // =========================================================================
    // TEST 1: Preservation — positive-price item, repair produces no events
    //
    // Property: For all orders where no cart item satisfies the broken condition
    // (price=0 AND DISCOUNT voucher AND no existing stock event), calling
    // repairOrders(orderIds) produces no new ProductStockEvent records.
    //
    // Test case: order with cart item (price=200, no voucher)
    //
    // EXPECTED OUTCOME ON UNFIXED CODE: PASSES (trivially — no repair logic exists)
    // EXPECTED OUTCOME ON FIXED CODE:   PASSES (positive-price items are never repaired)
    //
    // Validates: Requirements 3.2, 3.4
    // =========================================================================

    /**
     * Preservation — positive-price item: repair produces no events.
     *
     * An order with a cart item having price > 0 does not satisfy the broken condition.
     * Calling repairOrders must not create any ProductStockEvent for it.
     *
     * **Validates: Requirements 3.2, 3.4**
     */
    @Test
    void preservation_positivePrice_repairProducesNoEvents() {
        Cart cart = buildCart(200, null, null); // price=200, no voucher

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
        when(cartRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(cart));

        RepairResultResponse result = adminOrderRepairService.repairOrders(List.of(ORDER_ID));

        // Preservation: no stock event should be created for a positive-price item
        verify(productStockEventRepository, never()).save(any());

        assertThat(result.getRepairedCount())
                .as("Positive-price item: repairedCount should be 0")
                .isEqualTo(0);

        assertThat(result.getSkippedCount())
                .as("Positive-price item: skippedCount should be 0")
                .isEqualTo(0);
    }

    // =========================================================================
    // TEST 2: Preservation — FREE_PRODUCT zero-price item, repair produces no events
    //
    // Property: For all FREE_PRODUCT zero-price cart items, the repair endpoint
    // never creates a ProductStockEvent for them.
    //
    // Test case: order with cart item (price=0, voucherType=FREE_PRODUCT)
    //
    // EXPECTED OUTCOME ON UNFIXED CODE: PASSES (trivially — no repair logic exists)
    // EXPECTED OUTCOME ON FIXED CODE:   PASSES (FREE_PRODUCT items are never repaired)
    //
    // Validates: Requirements 3.2, 3.4
    // =========================================================================

    /**
     * Preservation — FREE_PRODUCT zero-price item: repair produces no events.
     *
     * A FREE_PRODUCT zero-price cart item does not satisfy the broken condition
     * (voucherType != DISCOUNT). Calling repairOrders must not create any
     * ProductStockEvent for it — stock was already deducted at voucher application time.
     *
     * **Validates: Requirements 3.2, 3.4**
     */
    @Test
    void preservation_freeProductVoucher_repairProducesNoEvents() {
        Cart cart = buildCart(0, VA_ID, null); // price=0, FREE_PRODUCT voucher
        VoucherApplication va = buildVoucher(VoucherType.FREE_PRODUCT);

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
        when(cartRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(cart));
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(va));

        RepairResultResponse result = adminOrderRepairService.repairOrders(List.of(ORDER_ID));

        // Preservation: FREE_PRODUCT items must never be repaired
        verify(productStockEventRepository, never()).save(any());

        assertThat(result.getRepairedCount())
                .as("FREE_PRODUCT item: repairedCount should be 0")
                .isEqualTo(0);
    }

    // =========================================================================
    // TEST 3: Preservation — already-repaired order is not double-repaired (idempotency)
    //
    // Property: For all orders where a broken cart item already has a matching
    // ProductStockEvent, calling repairOrders again does not create a duplicate event.
    //
    // Test case: order with cart item (price=0, voucherType=DISCOUNT, variantId set)
    //            that already has a matching ORDER_DEDUCTION stock event.
    //
    // EXPECTED OUTCOME ON UNFIXED CODE: PASSES (trivially — no repair logic exists)
    // EXPECTED OUTCOME ON FIXED CODE:   PASSES (idempotency check skips already-repaired items)
    //
    // Validates: Requirements 3.4
    // =========================================================================

    /**
     * Preservation — already-repaired order: repair is idempotent.
     *
     * An order with a broken cart item (price=0, DISCOUNT voucher) that already has a
     * matching ProductStockEvent with source=ORDER_DEDUCTION must not be double-repaired.
     * Calling repairOrders again must skip it and not create a duplicate event.
     *
     * **Validates: Requirements 3.4**
     */
    @Test
    void preservation_alreadyRepairedOrder_repairIsIdempotent() {
        Cart cart = buildCart(0, VA_ID, VARIANT_ID); // price=0, DISCOUNT voucher, with variantId
        VoucherApplication va = buildVoucher(VoucherType.DISCOUNT);

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
        when(cartRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(cart));
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(va));
        // Already repaired: a matching ORDER_DEDUCTION stock event already exists
        when(productStockEventRepository.existsBySourceReferenceIdAndSourceAndProductIdAndVariantId(
                ORDER_ID, StockEventSource.ORDER_DEDUCTION, PRODUCT_ID, VARIANT_ID))
                .thenReturn(true);

        RepairResultResponse result = adminOrderRepairService.repairOrders(List.of(ORDER_ID));

        // Idempotency: no duplicate stock event should be created
        verify(productStockEventRepository, never()).save(any());

        assertThat(result.getSkippedCount())
                .as("Already-repaired item: skippedCount should be 1")
                .isEqualTo(1);

        assertThat(result.getRepairedCount())
                .as("Already-repaired item: repairedCount should be 0")
                .isEqualTo(0);
    }

    // =========================================================================
    // TEST 4: Preservation — FREE_PRODUCT zero-price item (no variantId), never creates event
    //
    // Property: For all FREE_PRODUCT zero-price cart items (including those without a variantId),
    // the repair endpoint never creates a ProductStockEvent for them.
    //
    // Test case: order with cart item (price=0, voucherType=FREE_PRODUCT, no variantId)
    //
    // EXPECTED OUTCOME ON UNFIXED CODE: PASSES (trivially — no repair logic exists)
    // EXPECTED OUTCOME ON FIXED CODE:   PASSES (FREE_PRODUCT items are never repaired)
    //
    // Validates: Requirements 3.2
    // =========================================================================

    /**
     * Preservation — FREE_PRODUCT zero-price item (no variantId): never creates stock event.
     *
     * A FREE_PRODUCT zero-price cart item without a variantId (ACCESSORIES path) must never
     * have a ProductStockEvent created by the repair endpoint. The repair logic must
     * discriminate by voucherType, not by price alone.
     *
     * **Validates: Requirements 3.2**
     */
    @Test
    void preservation_freeProductZeroPriceItem_neverCreatesStockEvent() {
        Cart cart = buildCart(0, VA_ID, null); // price=0, FREE_PRODUCT voucher, no variantId
        VoucherApplication va = buildVoucher(VoucherType.FREE_PRODUCT);

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
        when(cartRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(cart));
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(va));

        RepairResultResponse result = adminOrderRepairService.repairOrders(List.of(ORDER_ID));

        // FREE_PRODUCT items must never have a stock event created by repair
        verify(productStockEventRepository, never()).save(any());

        assertThat(result.getRepairedCount())
                .as("FREE_PRODUCT zero-price item (no variantId): repairedCount should be 0")
                .isEqualTo(0);
    }
}
