package com.oms.basket;

import com.oms.basket.dto.BasketItemResponse;
import com.oms.basket.dto.ConvertBasketRequest;
import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.*;
import com.oms.order.dto.OrderResponse;
import com.oms.product.*;
import com.oms.user.UserRepository;
import com.oms.voucher.VoucherApplication;
import com.oms.voucher.VoucherApplicationRepository;
import com.oms.voucher.VoucherType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Bug Condition Exploration Test — Voucher 100% Discount Fix
 *
 * This test validates Property 1: Bug Condition — 100%-Discounted Item Display and Stock Deduction
 * Validates: Requirements 1.1, 1.2, 1.3, 1.4
 *
 * EXPECTED OUTCOME ON UNFIXED CODE: Tests FAIL
 * Failure confirms both bugs exist:
 *   - Display bug: toResponse returns product.getPrice() instead of 0 for DISCOUNT-voucher items with price=0
 *   - Stock deduction bug: convertToOrder skips stock deduction for DISCOUNT-voucher items with price=0
 *
 * EXPECTED OUTCOME ON FIXED CODE: Tests PASS
 * This confirms both bugs are fixed.
 *
 * **Validates: Requirements 1.1, 1.2, 1.3, 1.4**
 */
@ExtendWith(MockitoExtension.class)
class VoucherDiscountBugExplorationTest {

    @Mock
    private BasketRepository basketRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductVariantRepository variantRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderService orderService;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private VoucherApplicationRepository voucherApplicationRepository;

    @Mock
    private ProductStockEventRepository productStockEventRepository;

    @Mock
    private OrderStatusEventRepository orderStatusEventRepository;

    @InjectMocks
    private BasketService basketService;

    // Shared test data
    private static final String USER_ID     = "55555555-5555-5555-5555-555555555555";
    private static final String PRODUCT_ID  = "10101010-1010-1010-1010-101010101010";
    private static final String VARIANT_ID  = "77777777-7777-7777-7777-777777777777";
    private static final String BASKET_ID   = "11111111-1111-1111-1111-111111111111";
    private static final String VA_ID       = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";
    private static final String CUSTOMER_ID = "33333333-3333-3333-3333-333333333333";
    private static final String ORDER_ID    = "00000000-0000-0000-0000-000000000001";

    private static final int PRODUCT_PRICE = 500;

    private Product product;
    private VoucherApplication discountVoucher;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(PRODUCT_ID);
        product.setName("Contact Lens");
        product.setCode("CL-001");
        product.setPrice(PRODUCT_PRICE);
        product.setTotalQuantity(50);

        discountVoucher = new VoucherApplication();
        discountVoucher.setId(VA_ID);
        discountVoucher.setVoucherCode("FULL100");
        discountVoucher.setVoucherType(VoucherType.DISCOUNT);
        discountVoucher.setDiscountAmount(PRODUCT_PRICE);
    }

    // -------------------------------------------------------------------------
    // Helper: build a basket item with price=0 and a DISCOUNT voucher
    // -------------------------------------------------------------------------

    private Basket buildDiscountedToZeroBasket(boolean withVariant) {
        Basket basket = new Basket();
        basket.setId(BASKET_ID);
        basket.setUserId(USER_ID);
        basket.setProductId(PRODUCT_ID);
        basket.setPrice(0);                  // 100% discount applied
        basket.setQuantity(1);
        basket.setVoucherApplicationId(VA_ID);
        if (withVariant) {
            basket.setVariantId(VARIANT_ID);
        }
        return basket;
    }

    // =========================================================================
    // DISPLAY BUG TESTS
    // =========================================================================

    /**
     * Display bug — CONTACT_LENS (with variantId):
     * A basket item with price=0 caused by a DISCOUNT voucher should display price=0.
     * On unfixed code, toResponse returns product.getPrice() (500) instead of 0.
     *
     * EXPECTED OUTCOME ON UNFIXED CODE: FAILS (returns 500 instead of 0)
     * EXPECTED OUTCOME ON FIXED CODE:   PASSES
     *
     * Validates: Requirement 1.1 (current defect), 2.1 (expected behavior)
     */
    @Test
    void displayBug_contactLens_discountVoucherReducesPriceToZero_shouldDisplayZero() {
        Basket basket = buildDiscountedToZeroBasket(true);

        ProductVariant variant = new ProductVariant();
        variant.setId(VARIANT_ID);
        variant.setPower(new BigDecimal("1.50"));
        variant.setQuantity(10);

        when(variantRepository.findById(VARIANT_ID)).thenReturn(Optional.of(variant));
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(discountVoucher));

        BasketItemResponse response = basketService.toResponse(basket, product);

        // Bug condition: basket.price == 0 AND voucherType == DISCOUNT
        // Expected: response.price == 0 (the discounted price)
        // Unfixed code returns: product.getPrice() == 500
        assertThat(response.getPrice())
                .as("CONTACT_LENS with 100%% DISCOUNT voucher: response.price should be 0, not product price (%d)", PRODUCT_PRICE)
                .isEqualTo(0);
    }

    /**
     * Display bug — ACCESSORIES (no variantId):
     * A basket item with price=0 caused by a DISCOUNT voucher should display price=0.
     * On unfixed code, toResponse returns product.getPrice() (500) instead of 0.
     *
     * EXPECTED OUTCOME ON UNFIXED CODE: FAILS (returns 500 instead of 0)
     * EXPECTED OUTCOME ON FIXED CODE:   PASSES
     *
     * Validates: Requirement 1.1 (current defect), 2.1 (expected behavior)
     */
    @Test
    void displayBug_accessories_discountVoucherReducesPriceToZero_shouldDisplayZero() {
        Basket basket = buildDiscountedToZeroBasket(false); // no variantId → ACCESSORIES

        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(discountVoucher));

        BasketItemResponse response = basketService.toResponse(basket, product);

        // Bug condition: basket.price == 0 AND voucherType == DISCOUNT
        // Expected: response.price == 0 (the discounted price)
        // Unfixed code returns: product.getPrice() == 500
        assertThat(response.getPrice())
                .as("ACCESSORIES with 100%% DISCOUNT voucher: response.price should be 0, not product price (%d)", PRODUCT_PRICE)
                .isEqualTo(0);
    }

    // =========================================================================
    // STOCK DEDUCTION BUG TESTS
    // =========================================================================

    /**
     * Stock deduction bug — CONTACT_LENS (with variantId):
     * When a basket with a 0-price DISCOUNT-voucher item is converted to an order,
     * ProductVariant.quantity should be decremented and a ProductStockEvent with
     * source ORDER_DEDUCTION should be created.
     * On unfixed code, the stock deduction block is skipped entirely.
     *
     * EXPECTED OUTCOME ON UNFIXED CODE: FAILS (stock not deducted, no event created)
     * EXPECTED OUTCOME ON FIXED CODE:   PASSES
     *
     * Validates: Requirements 1.2, 1.4 (current defects), 2.2, 2.4 (expected behavior)
     */
    @Test
    void stockDeductionBug_contactLens_discountVoucherReducesPriceToZero_shouldDeductStock() {
        Basket basket = buildDiscountedToZeroBasket(true);

        Customer customer = new Customer();
        customer.setId(CUSTOMER_ID);
        customer.setName("Test Customer");

        Order savedOrder = new Order();
        savedOrder.setId(ORDER_ID);
        savedOrder.setCustomerId(CUSTOMER_ID);
        savedOrder.setStatus(OrderStatus.DRAFT);
        savedOrder.setTotalPrice(0);
        savedOrder.setTotalQuantity(1);

        Cart savedCart = new Cart();
        savedCart.setId("cccccccc-cccc-cccc-cccc-cccccccccccc");

        ConvertBasketRequest request = new ConvertBasketRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setNote("Test order");

        when(basketRepository.findByUserId(USER_ID)).thenReturn(List.of(basket));
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(cartRepository.save(any(Cart.class))).thenReturn(savedCart);
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(discountVoucher));
        when(orderService.toResponse(any(Order.class), any())).thenAnswer(inv -> {
            OrderResponse r = new OrderResponse();
            r.setId(ORDER_ID);
            return r;
        });

        basketService.convertToOrder(USER_ID, request);

        // Bug condition: basket.price == 0 AND voucherType == DISCOUNT AND variantId set
        // Expected: decrementVariantQuantity called for the variant
        // Unfixed code: decrementVariantQuantity is NEVER called (price > 0 guard fails)
        verify(orderService, times(1))
                .decrementVariantQuantity(
                        eq(VARIANT_ID),
                        eq(1)
                );

        // Expected: ProductStockEvent saved with source ORDER_DEDUCTION
        // Unfixed code: productStockEventRepository.save is NEVER called
        ArgumentCaptor<ProductStockEvent> eventCaptor = ArgumentCaptor.forClass(ProductStockEvent.class);
        verify(productStockEventRepository, atLeastOnce()).save(eventCaptor.capture());

        boolean hasOrderDeductionEvent = eventCaptor.getAllValues().stream()
                .anyMatch(e -> e.getSource() == StockEventSource.ORDER_DEDUCTION
                        && VARIANT_ID.equals(e.getVariantId()));

        assertThat(hasOrderDeductionEvent)
                .as("CONTACT_LENS with 100%% DISCOUNT voucher: a ProductStockEvent with source ORDER_DEDUCTION and variantId=%s should have been created", VARIANT_ID)
                .isTrue();
    }

    /**
     * Stock deduction bug — ACCESSORIES (no variantId):
     * When a basket with a 0-price DISCOUNT-voucher item is converted to an order,
     * Product.total_quantity should be decremented and a ProductStockEvent with
     * source ORDER_DEDUCTION should be created.
     * On unfixed code, the stock deduction block is skipped entirely.
     *
     * EXPECTED OUTCOME ON UNFIXED CODE: FAILS (stock not deducted, no event created)
     * EXPECTED OUTCOME ON FIXED CODE:   PASSES
     *
     * Validates: Requirements 1.3, 1.4 (current defects), 2.3, 2.4 (expected behavior)
     */
    @Test
    void stockDeductionBug_accessories_discountVoucherReducesPriceToZero_shouldDeductStock() {
        Basket basket = buildDiscountedToZeroBasket(false); // no variantId → ACCESSORIES

        Customer customer = new Customer();
        customer.setId(CUSTOMER_ID);
        customer.setName("Test Customer");

        Order savedOrder = new Order();
        savedOrder.setId(ORDER_ID);
        savedOrder.setCustomerId(CUSTOMER_ID);
        savedOrder.setStatus(OrderStatus.DRAFT);
        savedOrder.setTotalPrice(0);
        savedOrder.setTotalQuantity(1);

        Cart savedCart = new Cart();
        savedCart.setId("cccccccc-cccc-cccc-cccc-cccccccccccc");

        ConvertBasketRequest request = new ConvertBasketRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setNote("Test order");

        // For ACCESSORIES path, productRepository.findById is called inside the stock deduction block
        when(basketRepository.findByUserId(USER_ID)).thenReturn(List.of(basket));
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(cartRepository.save(any(Cart.class))).thenReturn(savedCart);
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(discountVoucher));
        when(orderService.toResponse(any(Order.class), any())).thenAnswer(inv -> {
            OrderResponse r = new OrderResponse();
            r.setId(ORDER_ID);
            return r;
        });

        basketService.convertToOrder(USER_ID, request);

        // Bug condition: basket.price == 0 AND voucherType == DISCOUNT AND no variantId
        // Expected: product.totalQuantity decremented (product saved with reduced quantity)
        // Unfixed code: productRepository.save is NEVER called for stock deduction (price > 0 guard fails)
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository, atLeastOnce()).save(productCaptor.capture());

        boolean stockWasDeducted = productCaptor.getAllValues().stream()
                .anyMatch(p -> PRODUCT_ID.equals(p.getId()) && p.getTotalQuantity() < 50);

        assertThat(stockWasDeducted)
                .as("ACCESSORIES with 100%% DISCOUNT voucher: product.totalQuantity should have been decremented from 50")
                .isTrue();

        // Expected: ProductStockEvent saved with source ORDER_DEDUCTION
        // Unfixed code: productStockEventRepository.save is NEVER called
        ArgumentCaptor<ProductStockEvent> eventCaptor = ArgumentCaptor.forClass(ProductStockEvent.class);
        verify(productStockEventRepository, atLeastOnce()).save(eventCaptor.capture());

        boolean hasOrderDeductionEvent = eventCaptor.getAllValues().stream()
                .anyMatch(e -> e.getSource() == StockEventSource.ORDER_DEDUCTION
                        && e.getVariantId() == null
                        && PRODUCT_ID.equals(e.getProductId()));

        assertThat(hasOrderDeductionEvent)
                .as("ACCESSORIES with 100%% DISCOUNT voucher: a ProductStockEvent with source ORDER_DEDUCTION and no variantId should have been created")
                .isTrue();
    }
}
