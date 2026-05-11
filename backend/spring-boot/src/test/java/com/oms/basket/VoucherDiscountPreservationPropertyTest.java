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
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.lifecycle.BeforeTry;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Preservation Property Tests — Voucher 100% Discount Fix
 *
 * This test validates Property 2: Preservation — Non-Bug-Condition Items Are Unaffected
 * Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5
 *
 * EXPECTED OUTCOME ON UNFIXED CODE: Tests PASS
 * These tests confirm the baseline behavior that must be preserved after the fix.
 * They cover all inputs where isBugCondition(basket) is FALSE:
 *   - Property A: price > 0 (any voucher or none) → toResponse returns price == basket.price
 *   - Property B: price == 0 + FREE_PRODUCT → toResponse returns price == product.getPrice() and originalPrice == product.getPrice()
 *   - Property C: price == 0 + FREE_PRODUCT → convertToOrder skips stock deduction (no ProductStockEvent)
 *   - Property D: price == 0 + no voucherApplicationId → convertToOrder skips stock deduction
 *   - Property E: price > 0 + DISCOUNT (partial discount) → toResponse returns price == basket.price and convertToOrder deducts stock
 *
 * EXPECTED OUTCOME ON FIXED CODE: Tests STILL PASS (no regressions)
 *
 * **Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5**
 */
class VoucherDiscountPreservationPropertyTest {

    // Mocks — re-initialised before each @Property via @BeforeProperty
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

    private BasketService basketService;

    // Fixed IDs used across all properties
    private static final String USER_ID     = "55555555-5555-5555-5555-555555555555";
    private static final String PRODUCT_ID  = "10101010-1010-1010-1010-101010101010";
    private static final String VARIANT_ID  = "77777777-7777-7777-7777-777777777777";
    private static final String BASKET_ID   = "11111111-1111-1111-1111-111111111111";
    private static final String VA_ID       = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";
    private static final String CUSTOMER_ID = "33333333-3333-3333-3333-333333333333";
    private static final String ORDER_ID    = "00000000-0000-0000-0000-000000000001";

    @BeforeTry
    void initMocks() {
        MockitoAnnotations.openMocks(this);
        basketService = new BasketService(
                basketRepository, productRepository, variantRepository,
                userRepository, orderService, orderRepository, cartRepository,
                customerRepository, voucherApplicationRepository,
                productStockEventRepository, orderStatusEventRepository);
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private Product buildProduct(int price) {
        Product product = new Product();
        product.setId(PRODUCT_ID);
        product.setName("Test Product");
        product.setCode("TP-001");
        product.setPrice(price);
        product.setTotalQuantity(50);
        return product;
    }

    private Basket buildBasket(int price, String voucherApplicationId, boolean withVariant) {
        Basket basket = new Basket();
        basket.setId(BASKET_ID);
        basket.setUserId(USER_ID);
        basket.setProductId(PRODUCT_ID);
        basket.setPrice(price);
        basket.setQuantity(1);
        basket.setVoucherApplicationId(voucherApplicationId);
        if (withVariant) {
            basket.setVariantId(VARIANT_ID);
        }
        return basket;
    }

    private VoucherApplication buildVoucher(VoucherType type, int discountAmount) {
        VoucherApplication va = new VoucherApplication();
        va.setId(VA_ID);
        va.setVoucherCode("TEST-VOUCHER");
        va.setVoucherType(type);
        va.setDiscountAmount(discountAmount);
        return va;
    }

    private void setupConvertToOrderMocks(Basket basket, Product product) {
        Customer customer = new Customer();
        customer.setId(CUSTOMER_ID);
        customer.setName("Test Customer");

        Order savedOrder = new Order();
        savedOrder.setId(ORDER_ID);
        savedOrder.setCustomerId(CUSTOMER_ID);
        savedOrder.setStatus(OrderStatus.DRAFT);
        savedOrder.setTotalPrice(basket.getPrice());
        savedOrder.setTotalQuantity(1);

        Cart savedCart = new Cart();
        savedCart.setId("cccccccc-cccc-cccc-cccc-cccccccccccc");

        when(basketRepository.findByUserId(USER_ID)).thenReturn(List.of(basket));
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(cartRepository.save(any(Cart.class))).thenReturn(savedCart);
        when(orderService.toResponse(any(Order.class), any())).thenAnswer(inv -> {
            OrderResponse r = new OrderResponse();
            r.setId(ORDER_ID);
            return r;
        });
        if (product != null) {
            when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        }
    }

    // =========================================================================
    // Property A: price > 0 → toResponse returns price == basket.price
    // Validates: Requirement 3.1, 3.5
    // =========================================================================

    /**
     * Property A: For all basket items with price > 0 (no voucher),
     * toResponse always returns response.price == basket.price.
     *
     * This is the baseline behavior for positive-price items without any voucher.
     * Must be preserved after the fix.
     *
     * **Validates: Requirements 3.1**
     */
    @Property(tries = 200)
    void propertyA_positivePrice_noVoucher_toResponseReturnBasketPrice(
            @ForAll @IntRange(min = 1, max = 100_000) int basketPrice,
            @ForAll @IntRange(min = 1, max = 100_000) int productPrice) {

        Product product = buildProduct(productPrice);
        Basket basket = buildBasket(basketPrice, null, false);

        BasketItemResponse response = basketService.toResponse(basket, product);

        assertThat(response.getPrice())
                .as("price > 0, no voucher: response.price should equal basket.price (%d), not product.price (%d)",
                        basketPrice, productPrice)
                .isEqualTo(basketPrice);
    }

    /**
     * Property A (variant): For all basket items with price > 0 (no voucher, with variant),
     * toResponse always returns response.price == basket.price.
     *
     * **Validates: Requirements 3.1**
     */
    @Property(tries = 100)
    void propertyA_positivePrice_noVoucher_withVariant_toResponseReturnBasketPrice(
            @ForAll @IntRange(min = 1, max = 100_000) int basketPrice,
            @ForAll @IntRange(min = 1, max = 100_000) int productPrice) {

        Product product = buildProduct(productPrice);
        Basket basket = buildBasket(basketPrice, null, true);

        ProductVariant variant = new ProductVariant();
        variant.setId(VARIANT_ID);
        variant.setQuantity(10);
        when(variantRepository.findById(VARIANT_ID)).thenReturn(Optional.of(variant));

        BasketItemResponse response = basketService.toResponse(basket, product);

        assertThat(response.getPrice())
                .as("price > 0, no voucher, with variant: response.price should equal basket.price (%d)", basketPrice)
                .isEqualTo(basketPrice);
    }

    // =========================================================================
    // Property B: price == 0 + FREE_PRODUCT → toResponse returns product.getPrice()
    //             and originalPrice == product.getPrice()
    // Validates: Requirement 3.2, 3.3
    // =========================================================================

    /**
     * Property B: For all basket items with price == 0 and voucherType == FREE_PRODUCT,
     * toResponse always returns response.price == product.getPrice()
     * and response.originalPrice == product.getPrice().
     *
     * This is the baseline behavior for complimentary free-gift items.
     * Must be preserved after the fix.
     *
     * **Validates: Requirements 3.2, 3.3**
     */
    @Property(tries = 200)
    void propertyB_priceZero_freeProduct_toResponseReturnsProductPrice(
            @ForAll @IntRange(min = 1, max = 100_000) int productPrice) {

        Product product = buildProduct(productPrice);
        Basket basket = buildBasket(0, VA_ID, false);

        VoucherApplication freeProductVoucher = buildVoucher(VoucherType.FREE_PRODUCT, 0);
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(freeProductVoucher));

        BasketItemResponse response = basketService.toResponse(basket, product);

        assertThat(response.getPrice())
                .as("price == 0, FREE_PRODUCT: response.price should equal product.getPrice() (%d)", productPrice)
                .isEqualTo(productPrice);

        assertThat(response.getOriginalPrice())
                .as("price == 0, FREE_PRODUCT: response.originalPrice should equal product.getPrice() (%d)", productPrice)
                .isEqualTo(productPrice);
    }

    /**
     * Property B (variant): For all basket items with price == 0 and voucherType == FREE_PRODUCT
     * (with variant), toResponse always returns response.price == product.getPrice()
     * and response.originalPrice == product.getPrice().
     *
     * **Validates: Requirements 3.2, 3.3**
     */
    @Property(tries = 100)
    void propertyB_priceZero_freeProduct_withVariant_toResponseReturnsProductPrice(
            @ForAll @IntRange(min = 1, max = 100_000) int productPrice) {

        Product product = buildProduct(productPrice);
        Basket basket = buildBasket(0, VA_ID, true);

        VoucherApplication freeProductVoucher = buildVoucher(VoucherType.FREE_PRODUCT, 0);
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(freeProductVoucher));

        ProductVariant variant = new ProductVariant();
        variant.setId(VARIANT_ID);
        variant.setQuantity(5);
        when(variantRepository.findById(VARIANT_ID)).thenReturn(Optional.of(variant));

        BasketItemResponse response = basketService.toResponse(basket, product);

        assertThat(response.getPrice())
                .as("price == 0, FREE_PRODUCT, with variant: response.price should equal product.getPrice() (%d)", productPrice)
                .isEqualTo(productPrice);

        assertThat(response.getOriginalPrice())
                .as("price == 0, FREE_PRODUCT, with variant: response.originalPrice should equal product.getPrice() (%d)", productPrice)
                .isEqualTo(productPrice);
    }

    // =========================================================================
    // Property C: price == 0 + FREE_PRODUCT → convertToOrder skips stock deduction
    // Validates: Requirement 3.2
    // =========================================================================

    /**
     * Property C: For all basket items with price == 0 and voucherType == FREE_PRODUCT,
     * convertToOrder always skips stock deduction (no ProductStockEvent created).
     *
     * Free-gift items have stock deducted at voucher application time, not at order conversion.
     * This behavior must be preserved after the fix.
     *
     * **Validates: Requirements 3.2**
     */
    @Property(tries = 100)
    void propertyC_priceZero_freeProduct_convertToOrder_skipsStockDeduction(
            @ForAll @IntRange(min = 1, max = 100_000) int productPrice) {

        Product product = buildProduct(productPrice);
        Basket basket = buildBasket(0, VA_ID, false);

        VoucherApplication freeProductVoucher = buildVoucher(VoucherType.FREE_PRODUCT, 0);
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(freeProductVoucher));

        setupConvertToOrderMocks(basket, null); // no productRepository stub needed — stock block skipped

        ConvertBasketRequest request = new ConvertBasketRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setNote("Test order");

        basketService.convertToOrder(USER_ID, request);

        // Stock deduction must be skipped for FREE_PRODUCT items
        verify(productStockEventRepository, never()).save(any(ProductStockEvent.class));
        verify(orderService, never()).decrementVariantQuantity(any(), anyInt());
    }

    /**
     * Property C (variant): For all basket items with price == 0 and voucherType == FREE_PRODUCT
     * (with variant), convertToOrder always skips stock deduction.
     *
     * **Validates: Requirements 3.2**
     */
    @Property(tries = 100)
    void propertyC_priceZero_freeProduct_withVariant_convertToOrder_skipsStockDeduction(
            @ForAll @IntRange(min = 1, max = 100_000) int productPrice) {

        Product product = buildProduct(productPrice);
        Basket basket = buildBasket(0, VA_ID, true);

        VoucherApplication freeProductVoucher = buildVoucher(VoucherType.FREE_PRODUCT, 0);
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(freeProductVoucher));

        setupConvertToOrderMocks(basket, null);

        ConvertBasketRequest request = new ConvertBasketRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setNote("Test order");

        basketService.convertToOrder(USER_ID, request);

        // Stock deduction must be skipped for FREE_PRODUCT items (even with variant)
        verify(productStockEventRepository, never()).save(any(ProductStockEvent.class));
        verify(orderService, never()).decrementVariantQuantity(any(), anyInt());
    }

    // =========================================================================
    // Property D: price == 0 + no voucherApplicationId → convertToOrder skips stock deduction
    // Validates: Requirement 3.2 (legacy free gift)
    // =========================================================================

    /**
     * Property D: For all basket items with price == 0 and no voucherApplicationId
     * (legacy free-gift items), convertToOrder always skips stock deduction.
     *
     * Legacy free-gift items (no voucher record) must continue to skip stock deduction.
     * This behavior must be preserved after the fix.
     *
     * **Validates: Requirements 3.2**
     */
    @Property(tries = 100)
    void propertyD_priceZero_noVoucher_convertToOrder_skipsStockDeduction(
            @ForAll @IntRange(min = 1, max = 100_000) int productPrice) {

        Product product = buildProduct(productPrice);
        Basket basket = buildBasket(0, null, false); // no voucherApplicationId

        setupConvertToOrderMocks(basket, null);

        ConvertBasketRequest request = new ConvertBasketRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setNote("Test order");

        basketService.convertToOrder(USER_ID, request);

        // Stock deduction must be skipped for legacy free-gift items (price == 0, no voucher)
        verify(productStockEventRepository, never()).save(any(ProductStockEvent.class));
        verify(orderService, never()).decrementVariantQuantity(any(), anyInt());
    }

    /**
     * Property D (variant): For all basket items with price == 0 and no voucherApplicationId
     * (with variant), convertToOrder always skips stock deduction.
     *
     * **Validates: Requirements 3.2**
     */
    @Property(tries = 100)
    void propertyD_priceZero_noVoucher_withVariant_convertToOrder_skipsStockDeduction(
            @ForAll @IntRange(min = 1, max = 100_000) int productPrice) {

        Product product = buildProduct(productPrice);
        Basket basket = buildBasket(0, null, true); // no voucherApplicationId, with variant

        setupConvertToOrderMocks(basket, null);

        ConvertBasketRequest request = new ConvertBasketRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setNote("Test order");

        basketService.convertToOrder(USER_ID, request);

        // Stock deduction must be skipped for legacy free-gift items (price == 0, no voucher, with variant)
        verify(productStockEventRepository, never()).save(any(ProductStockEvent.class));
        verify(orderService, never()).decrementVariantQuantity(any(), anyInt());
    }

    // =========================================================================
    // Property E: price > 0 + DISCOUNT (partial discount) →
    //             toResponse returns price == basket.price AND convertToOrder deducts stock
    // Validates: Requirement 3.5
    // =========================================================================

    /**
     * Property E (display): For all basket items with price > 0 and voucherType == DISCOUNT
     * (partial discount), toResponse always returns response.price == basket.price.
     *
     * Partially-discounted items must continue to display the discounted price.
     * Must be preserved after the fix.
     *
     * **Validates: Requirements 3.5**
     */
    @Property(tries = 200)
    void propertyE_positivePrice_discountVoucher_toResponseReturnsBasketPrice(
            @ForAll @IntRange(min = 1, max = 100_000) int basketPrice,
            @ForAll @IntRange(min = 1, max = 100_000) int productPrice,
            @ForAll @IntRange(min = 1, max = 100_000) int discountAmount) {

        Product product = buildProduct(productPrice);
        Basket basket = buildBasket(basketPrice, VA_ID, false);

        VoucherApplication discountVoucher = buildVoucher(VoucherType.DISCOUNT, discountAmount);
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(discountVoucher));

        BasketItemResponse response = basketService.toResponse(basket, product);

        assertThat(response.getPrice())
                .as("price > 0, DISCOUNT voucher: response.price should equal basket.price (%d), not product.price (%d)",
                        basketPrice, productPrice)
                .isEqualTo(basketPrice);
    }

    /**
     * Property E (stock deduction — ACCESSORIES): For all basket items with price > 0
     * and voucherType == DISCOUNT (partial discount, no variant),
     * convertToOrder deducts stock (product.totalQuantity decremented, ProductStockEvent created).
     *
     * **Validates: Requirements 3.5**
     */
    @Property(tries = 100)
    void propertyE_positivePrice_discountVoucher_accessories_convertToOrder_deductsStock(
            @ForAll @IntRange(min = 1, max = 100_000) int basketPrice,
            @ForAll @IntRange(min = 1, max = 100_000) int discountAmount) {

        int initialStock = 50;
        Product product = buildProduct(basketPrice); // product price doesn't matter for stock
        product.setTotalQuantity(initialStock);

        Basket basket = buildBasket(basketPrice, VA_ID, false); // no variant → ACCESSORIES path

        VoucherApplication discountVoucher = buildVoucher(VoucherType.DISCOUNT, discountAmount);
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(discountVoucher));

        setupConvertToOrderMocks(basket, product);

        ConvertBasketRequest request = new ConvertBasketRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setNote("Test order");

        basketService.convertToOrder(USER_ID, request);

        // Stock deduction must happen for positive-price DISCOUNT items (ACCESSORIES path)
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository, atLeastOnce()).save(productCaptor.capture());

        boolean stockWasDeducted = productCaptor.getAllValues().stream()
                .anyMatch(p -> PRODUCT_ID.equals(p.getId()) && p.getTotalQuantity() < initialStock);

        assertThat(stockWasDeducted)
                .as("price > 0, DISCOUNT voucher, ACCESSORIES: product.totalQuantity should have been decremented from %d", initialStock)
                .isTrue();

        // ProductStockEvent must be created with source ORDER_DEDUCTION
        ArgumentCaptor<ProductStockEvent> eventCaptor = ArgumentCaptor.forClass(ProductStockEvent.class);
        verify(productStockEventRepository, atLeastOnce()).save(eventCaptor.capture());

        boolean hasOrderDeductionEvent = eventCaptor.getAllValues().stream()
                .anyMatch(e -> e.getSource() == StockEventSource.ORDER_DEDUCTION
                        && e.getVariantId() == null
                        && PRODUCT_ID.equals(e.getProductId()));

        assertThat(hasOrderDeductionEvent)
                .as("price > 0, DISCOUNT voucher, ACCESSORIES: a ProductStockEvent with source ORDER_DEDUCTION should have been created")
                .isTrue();
    }

    /**
     * Property E (stock deduction — CONTACT_LENS): For all basket items with price > 0
     * and voucherType == DISCOUNT (partial discount, with variant),
     * convertToOrder deducts variant stock (decrementVariantQuantity called, ProductStockEvent created).
     *
     * **Validates: Requirements 3.5**
     */
    @Property(tries = 100)
    void propertyE_positivePrice_discountVoucher_contactLens_convertToOrder_deductsStock(
            @ForAll @IntRange(min = 1, max = 100_000) int basketPrice,
            @ForAll @IntRange(min = 1, max = 100_000) int discountAmount) {

        Product product = buildProduct(basketPrice);
        Basket basket = buildBasket(basketPrice, VA_ID, true); // with variant → CONTACT_LENS path

        VoucherApplication discountVoucher = buildVoucher(VoucherType.DISCOUNT, discountAmount);
        when(voucherApplicationRepository.findById(VA_ID)).thenReturn(Optional.of(discountVoucher));

        setupConvertToOrderMocks(basket, null); // no productRepository stub needed for variant path

        ConvertBasketRequest request = new ConvertBasketRequest();
        request.setCustomerId(CUSTOMER_ID);
        request.setNote("Test order");

        basketService.convertToOrder(USER_ID, request);

        // decrementVariantQuantity must be called for positive-price DISCOUNT items (CONTACT_LENS path)
        verify(orderService, times(1)).decrementVariantQuantity(eq(VARIANT_ID), eq(1));

        // ProductStockEvent must be created with source ORDER_DEDUCTION
        ArgumentCaptor<ProductStockEvent> eventCaptor = ArgumentCaptor.forClass(ProductStockEvent.class);
        verify(productStockEventRepository, atLeastOnce()).save(eventCaptor.capture());

        boolean hasOrderDeductionEvent = eventCaptor.getAllValues().stream()
                .anyMatch(e -> e.getSource() == StockEventSource.ORDER_DEDUCTION
                        && VARIANT_ID.equals(e.getVariantId()));

        assertThat(hasOrderDeductionEvent)
                .as("price > 0, DISCOUNT voucher, CONTACT_LENS: a ProductStockEvent with source ORDER_DEDUCTION and variantId=%s should have been created", VARIANT_ID)
                .isTrue();
    }
}
