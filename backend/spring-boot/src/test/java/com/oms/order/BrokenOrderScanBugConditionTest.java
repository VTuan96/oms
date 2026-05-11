package com.oms.order;

// NOTE: This test will not compile until AdminOrderRepairService (task 7.2) and
// BrokenOrderResponse (task 7.3) are implemented. The @Disabled annotation ensures
// it is skipped at runtime once those classes exist.
//
// Bug Condition Exploration Test — Broken Order Scan (Phase 2)
//
// Property 1: Bug Condition — Missing Stock Events for 100%-Discounted Cart Items
//
// EXPECTED OUTCOME BEFORE TASK 7 IMPLEMENTATION:
//   Test class is @Disabled (compiles but skipped once task 7 classes exist).
//   Before task 7 classes exist, this file will not compile — that is the expected
//   failure confirming the scan endpoint does not yet exist.
//
// EXPECTED OUTCOME AFTER TASK 7 IMPLEMENTATION: Tests PASS
//   Confirms the scan endpoint correctly identifies broken orders and excludes
//   non-broken ones (idempotency).
//
// Counterexample documented:
//   "broken order with DISCOUNT-voucher zero-price cart item is not returned by
//    any existing endpoint (AdminOrderRepairService does not exist yet)"
//
// Validates: Requirements 1.2, 1.3, 1.4

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.dto.BrokenOrderResponse;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.StockEventSource;
import com.oms.product.ProductStockEventRepository;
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
import static org.mockito.Mockito.*;

/**
 * Bug Condition Exploration Test — Broken Order Scan (Phase 2)
 *
 * Property 1: Bug Condition — Missing Stock Events for 100%-Discounted Cart Items
 *
 * EXPECTED OUTCOME BEFORE TASK 7 IMPLEMENTATION: Test class is @Disabled (compiles but skipped)
 * EXPECTED OUTCOME AFTER TASK 7 IMPLEMENTATION: Tests PASS (confirms scan endpoint works)
 *
 * Validates: Requirements 1.2, 1.3, 1.4
 */
@ExtendWith(MockitoExtension.class)
class BrokenOrderScanBugConditionTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartRepository cartRepository;
    @Mock private VoucherApplicationRepository voucherApplicationRepository;
    @Mock private ProductStockEventRepository productStockEventRepository;
    @Mock private ProductRepository productRepository;
    @Mock private CustomerRepository customerRepository;

    @InjectMocks
    private AdminOrderRepairService adminOrderRepairService;

    // -------------------------------------------------------------------------
    // Shared test constants
    // -------------------------------------------------------------------------

    private static final String ORDER_ID     = "00000000-0000-0000-0000-000000000001";
    private static final String CUSTOMER_ID  = "33333333-3333-3333-3333-333333333333";
    private static final String PRODUCT_ID   = "10101010-1010-1010-1010-101010101010";
    private static final String VARIANT_ID   = "77777777-7777-7777-7777-777777777777";
    private static final String CART_ID      = "cccccccc-cccc-cccc-cccc-cccccccccccc";
    private static final String VA_ID        = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";

    private Order order;
    private Customer customer;
    private Product product;

    @BeforeEach
    void setUp() {
        order = new Order();
        order.setId(ORDER_ID);
        order.setCustomerId(CUSTOMER_ID);
        order.setStatus(OrderStatus.DRAFT);
        order.setTotalPrice(0);
        order.setTotalQuantity(1);
        order.setCreatedAt(LocalDateTime.now());

        customer = new Customer();
        customer.setId(CUSTOMER_ID);
        customer.setName("Test Customer");

        product = new Product();
        product.setId(PRODUCT_ID);
        product.setName("Contact Lens");
        product.setCode("CL-001");
        product.setPrice(500);
        product.setTotalQuantity(50);
    }

    // -------------------------------------------------------------------------
    // Helper: build a Cart item with price=0 and a DISCOUNT voucher
    // -------------------------------------------------------------------------

    private Cart buildDiscountedToZeroCart(boolean withVariant) {
        Cart cart = new Cart();
        cart.setId(CART_ID);
        cart.setOrderId(ORDER_ID);
        cart.setCustomerId(CUSTOMER_ID);
        cart.setProductId(PRODUCT_ID);
        cart.setPrice(0);                    // 100% discount applied
        cart.setQuantity(1);
        cart.setVoucherApplicationId(VA_ID);
        cart.setCreatedAt(LocalDateTime.now());
        if (withVariant) {
            cart.setVariantId(VARIANT_ID);
        }
        return cart;
    }

    private VoucherApplication buildDiscountVoucher() {
        VoucherApplication va = new VoucherApplication();
        va.setId(VA_ID);
        va.setVoucherCode("FULL100");
        va.setVoucherType(VoucherType.DISCOUNT);
        va.setDiscountAmount(500);
        va.setAppliedAt(LocalDateTime.now());
        va.setCartItemId(CART_ID);
        return va;
    }

    private VoucherApplication buildFreeProductVoucher() {
        VoucherApplication va = new VoucherApplication();
        va.setId(VA_ID);
        va.setVoucherCode("FREEGIFT");
        va.setVoucherType(VoucherType.FREE_PRODUCT);
        va.setFreeProductId(PRODUCT_ID);
        va.setFreeProductQuantity(1);
        va.setAppliedAt(LocalDateTime.now());
        va.setCartItemId(CART_ID);
        return va;
    }

    // =========================================================================
    // TEST 1: Broken order detection — CONTACT_LENS (with variantId)
    // =========================================================================

    /**
     * Broken order detection — CONTACT_LENS (with variantId):
     * An order with a cart item (price=0, voucherType=DISCOUNT, variantId set, no matching
     * ProductStockEvent) should appear in the scan result.
     *
     * Bug condition: cart.price == 0 AND voucherType == DISCOUNT AND variantId set
     *                AND no ProductStockEvent(ORDER_DEDUCTION, orderId, productId, variantId) exists
     *
     * EXPECTED OUTCOME ON UNFIXED CODE: FAILS (AdminOrderRepairService does not exist)
     * EXPECTED OUTCOME ON FIXED CODE:   PASSES
     *
     * Validates: Requirements 1.2, 1.4
     */
    @Test
    void brokenOrderDetection_contactLens_appearsInScanResult() {
        Cart cart = buildDiscountedToZeroCart(true); // with variantId
        VoucherApplication va = buildDiscountVoucher();

        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(cartRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(cart));
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(va));
        when(productStockEventRepository.existsBySourceReferenceIdAndSourceAndProductIdAndVariantId(
                ORDER_ID, StockEventSource.ORDER_DEDUCTION, PRODUCT_ID, VARIANT_ID))
                .thenReturn(false); // no stock event exists → broken
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));

        List<BrokenOrderResponse> result = adminOrderRepairService.scanBrokenOrders();

        // Bug condition: broken order should appear in scan result
        assertThat(result)
                .as("CONTACT_LENS broken order should appear in scan result")
                .isNotEmpty();

        BrokenOrderResponse brokenOrder = result.stream()
                .filter(r -> ORDER_ID.equals(r.getOrderId()))
                .findFirst()
                .orElse(null);

        assertThat(brokenOrder)
                .as("Scan result should contain the broken order with id=%s", ORDER_ID)
                .isNotNull();

        assertThat(brokenOrder.getBrokenItems())
                .as("Broken order should have at least one broken item")
                .isNotEmpty();

        assertThat(brokenOrder.getBrokenItems().stream()
                .anyMatch(item -> CART_ID.equals(item.getCartItemId())
                        && VARIANT_ID.equals(item.getVariantId())))
                .as("Broken item should have cartItemId=%s and variantId=%s", CART_ID, VARIANT_ID)
                .isTrue();
    }

    // =========================================================================
    // TEST 2: Broken order detection — ACCESSORIES (no variantId)
    // =========================================================================

    /**
     * Broken order detection — ACCESSORIES (no variantId):
     * An order with a cart item (price=0, voucherType=DISCOUNT, no variantId, no matching
     * ProductStockEvent) should appear in the scan result.
     *
     * Bug condition: cart.price == 0 AND voucherType == DISCOUNT AND variantId == null
     *                AND no ProductStockEvent(ORDER_DEDUCTION, orderId, productId, null) exists
     *
     * EXPECTED OUTCOME ON UNFIXED CODE: FAILS (AdminOrderRepairService does not exist)
     * EXPECTED OUTCOME ON FIXED CODE:   PASSES
     *
     * Validates: Requirements 1.3, 1.4
     */
    @Test
    void brokenOrderDetection_accessories_appearsInScanResult() {
        Cart cart = buildDiscountedToZeroCart(false); // no variantId → ACCESSORIES
        VoucherApplication va = buildDiscountVoucher();

        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(cartRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(cart));
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(va));
        when(productStockEventRepository.existsBySourceReferenceIdAndSourceAndProductIdAndVariantId(
                ORDER_ID, StockEventSource.ORDER_DEDUCTION, PRODUCT_ID, null))
                .thenReturn(false); // no stock event exists → broken
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));

        List<BrokenOrderResponse> result = adminOrderRepairService.scanBrokenOrders();

        // Bug condition: broken order should appear in scan result
        assertThat(result)
                .as("ACCESSORIES broken order should appear in scan result")
                .isNotEmpty();

        assertThat(result.stream().anyMatch(r -> ORDER_ID.equals(r.getOrderId())))
                .as("Scan result should contain the broken order with id=%s", ORDER_ID)
                .isTrue();
    }

    // =========================================================================
    // TEST 3: Non-broken order — already has stock event (idempotency)
    // =========================================================================

    /**
     * Non-broken order exclusion — already has matching ProductStockEvent:
     * An order with a cart item (price=0, voucherType=DISCOUNT) that already has a matching
     * ProductStockEvent with source=ORDER_DEDUCTION should NOT appear in the scan result.
     * This confirms idempotency — already-repaired orders are excluded.
     *
     * EXPECTED OUTCOME ON UNFIXED CODE: FAILS (AdminOrderRepairService does not exist)
     * EXPECTED OUTCOME ON FIXED CODE:   PASSES
     *
     * Validates: Requirements 1.4 (idempotency)
     */
    @Test
    void nonBrokenOrder_alreadyHasStockEvent_doesNotAppearInScanResult() {
        Cart cart = buildDiscountedToZeroCart(true); // with variantId
        VoucherApplication va = buildDiscountVoucher();

        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(cartRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(cart));
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(va));
        when(productStockEventRepository.existsBySourceReferenceIdAndSourceAndProductIdAndVariantId(
                ORDER_ID, StockEventSource.ORDER_DEDUCTION, PRODUCT_ID, VARIANT_ID))
                .thenReturn(true); // stock event already exists → not broken

        List<BrokenOrderResponse> result = adminOrderRepairService.scanBrokenOrders();

        // Idempotency: order with existing stock event should NOT appear in scan result
        assertThat(result.stream().anyMatch(r -> ORDER_ID.equals(r.getOrderId())))
                .as("Order with existing ORDER_DEDUCTION stock event should NOT appear in scan result (idempotency)")
                .isFalse();
    }

    // =========================================================================
    // TEST 4: Non-broken order — FREE_PRODUCT voucher (not a broken order)
    // =========================================================================

    /**
     * Non-broken order exclusion — FREE_PRODUCT voucher:
     * An order with a cart item (price=0, voucherType=FREE_PRODUCT) should NOT appear in the
     * scan result. Free gifts are not broken — their stock was deducted at voucher application time.
     *
     * EXPECTED OUTCOME ON UNFIXED CODE: FAILS (AdminOrderRepairService does not exist)
     * EXPECTED OUTCOME ON FIXED CODE:   PASSES
     *
     * Validates: Requirements 1.2, 1.3 (free gifts excluded from scan)
     */
    @Test
    void nonBrokenOrder_freeProductVoucher_doesNotAppearInScanResult() {
        Cart cart = buildDiscountedToZeroCart(false); // price=0, no variantId
        VoucherApplication va = buildFreeProductVoucher(); // FREE_PRODUCT, not DISCOUNT

        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(cartRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(cart));
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(va));

        List<BrokenOrderResponse> result = adminOrderRepairService.scanBrokenOrders();

        // FREE_PRODUCT items are not broken — should NOT appear in scan result
        assertThat(result.stream().anyMatch(r -> ORDER_ID.equals(r.getOrderId())))
                .as("Order with FREE_PRODUCT voucher should NOT appear in scan result")
                .isFalse();
    }

    // =========================================================================
    // TEST 5: Non-broken order — positive price (not a broken order)
    // =========================================================================

    /**
     * Non-broken order exclusion — positive price:
     * An order with a cart item (price=200, no voucher) should NOT appear in the scan result.
     * Positive-price items always have stock deducted correctly.
     *
     * EXPECTED OUTCOME ON UNFIXED CODE: FAILS (AdminOrderRepairService does not exist)
     * EXPECTED OUTCOME ON FIXED CODE:   PASSES
     *
     * Validates: Requirements 1.2, 1.3 (positive-price items excluded from scan)
     */
    @Test
    void nonBrokenOrder_positivePrice_doesNotAppearInScanResult() {
        Cart cart = new Cart();
        cart.setId(CART_ID);
        cart.setOrderId(ORDER_ID);
        cart.setCustomerId(CUSTOMER_ID);
        cart.setProductId(PRODUCT_ID);
        cart.setPrice(200);                  // positive price — not a broken order
        cart.setQuantity(1);
        cart.setCreatedAt(LocalDateTime.now());
        // No voucherApplicationId

        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(cartRepository.findByOrderId(ORDER_ID)).thenReturn(List.of(cart));

        List<BrokenOrderResponse> result = adminOrderRepairService.scanBrokenOrders();

        // Positive-price items are not broken — should NOT appear in scan result
        assertThat(result.stream().anyMatch(r -> ORDER_ID.equals(r.getOrderId())))
                .as("Order with positive-price cart item should NOT appear in scan result")
                .isFalse();
    }
}
