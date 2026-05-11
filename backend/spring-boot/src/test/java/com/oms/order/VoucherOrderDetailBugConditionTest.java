package com.oms.order;

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.dto.CartItemResponse;
import com.oms.order.dto.OrderDetailResponse;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.user.User;
import com.oms.user.UserRepository;
import com.oms.voucher.DiscountType;
import com.oms.voucher.VoucherApplication;
import com.oms.voucher.VoucherApplicationRepository;
import com.oms.voucher.VoucherType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bug Condition Exploration Test — Voucher Application Null on Order Detail API
 *
 * Property 1: Bug Condition — Voucher Application Data Returned by Order Detail API
 *
 * CRITICAL: This test MUST FAIL on unfixed code — failure confirms the bug exists.
 * DO NOT attempt to fix the test or the code when it fails.
 *
 * GOAL: Surface counterexamples that demonstrate {@code voucherApplication} is null
 * even when {@code cart.voucher_application_id} is non-null in the DB.
 *
 * Setup approach: Data is set up directly via repositories to precisely reproduce
 * the bug condition — a Cart row with a non-null {@code voucher_application_id} FK
 * in the database, then calling {@code orderService.findById(orderId)}.
 *
 * EXPECTED OUTCOME ON UNFIXED CODE: Tests FAIL
 * Counterexample: orderService.findById(orderId) returns voucherApplication: null
 * even though cart.voucher_application_id is non-null in the DB.
 *
 * EXPECTED OUTCOME ON FIXED CODE: Tests PASS
 *
 * Validates: Requirements 1.3
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:voucherbugtest;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.flyway.enabled=false",
        "JWT_SECRET=test-secret-key-for-h2-integration-tests-only",
        // Enable open-in-view to simulate production HTTP request session scope,
        // so Product lazy-loading works and we can isolate the voucherApplication bug
        "spring.jpa.open-in-view=true"
})
class VoucherOrderDetailBugConditionTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private VoucherApplicationRepository voucherApplicationRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserRepository userRepository;

    private Customer testCustomer;
    private Product testProduct;
    private Product freeProduct;

    @BeforeEach
    @Transactional
    void setUp() {
        // Create a customer for order creation
        testCustomer = new Customer();
        testCustomer.setName("Bug Test Customer");
        testCustomer.setPhone("0900000001-" + System.nanoTime());
        testCustomer = customerRepository.save(testCustomer);

        // Create a main product (price = 100,000)
        testProduct = new Product();
        testProduct.setName("Test Lens");
        testProduct.setCode("LENS-BUG-" + System.nanoTime());
        testProduct.setPrice(100000);
        testProduct.setTotalQuantity(100);
        testProduct = productRepository.save(testProduct);

        // Create a free product for FREE_PRODUCT voucher tests
        freeProduct = new Product();
        freeProduct.setName("Free Lens Case");
        freeProduct.setCode("CASE-FREE-" + System.nanoTime());
        freeProduct.setPrice(0);
        freeProduct.setTotalQuantity(50);
        freeProduct = productRepository.save(freeProduct);
    }

    /**
     * Helper: create an Order with a single Cart item that has a VoucherApplication FK set.
     * This directly reproduces the bug condition in the DB without going through BasketService.
     */
    @Transactional
    Order createOrderWithVoucherApplication(VoucherApplication va) {
        Order order = new Order();
        order.setCustomerId(testCustomer.getId());
        order.setStatus(OrderStatus.DRAFT);
        order.setTotalPrice(va.getDiscountAmount() != null
                ? testProduct.getPrice() - va.getDiscountAmount()
                : testProduct.getPrice());
        order.setTotalQuantity(1);
        order.setCreatedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        Cart cart = new Cart();
        cart.setOrderId(order.getId());
        cart.setCustomerId(testCustomer.getId());
        cart.setProductId(testProduct.getId());
        cart.setPrice(va.getDiscountAmount() != null
                ? testProduct.getPrice() - va.getDiscountAmount()
                : testProduct.getPrice());
        cart.setQuantity(1);
        cart.setCreatedAt(LocalDateTime.now());
        // Set the FK — this is the bug condition: voucher_application_id is non-null in DB
        cart.setVoucherApplicationId(va.getId());
        cart = cartRepository.save(cart);

        // Link VA back to cart (mirrors what BasketService.convertToOrder does)
        va.setCartItemId(cart.getId());
        voucherApplicationRepository.save(va);

        return order;
    }

    /**
     * Test Case 1 — DISCOUNT voucher carry-through
     *
     * Create a FIXED DISCOUNT VoucherApplication (discountAmount=10,000), create a Cart with
     * voucher_application_id set (price=90,000), call orderService.findById(orderId), assert:
     *   - cartItemResponse.voucherApplication != null
     *   - cartItemResponse.voucherApplication.voucherCode == "SAVE10K"
     *   - cartItemResponse.originalPrice == cart.price + discountAmount == 90,000 + 10,000 == 100,000
     *
     * EXPECTED ON UNFIXED CODE: FAILS — voucherApplication is null despite non-null FK in DB
     */
    @Test
    void discountVoucher_carryThroughToOrderDetail_voucherApplicationIsNotNull() {
        // --- Step 1: Create a FIXED DISCOUNT VoucherApplication snapshot ---
        VoucherApplication va = new VoucherApplication();
        va.setVoucherCode("SAVE10K");
        va.setVoucherType(VoucherType.DISCOUNT);
        va.setDiscountType(DiscountType.FIXED);
        va.setDiscountValue(10000);
        va.setDiscountAmount(10000);
        va.setAppliedAt(LocalDateTime.now());
        va = voucherApplicationRepository.save(va);

        // --- Step 2: Create order + cart with voucher_application_id set in DB ---
        // cart.price = 100,000 - 10,000 = 90,000
        Order order = createOrderWithVoucherApplication(va);
        String orderId = order.getId();

        // --- Step 3: Call orderService.findById (the unfixed method, no @Transactional) ---
        OrderDetailResponse detail = orderService.findById(orderId);

        // --- Step 4: Assert voucherApplication is populated ---
        assertThat(detail.getItems()).isNotEmpty();

        CartItemResponse cartItem = detail.getItems().stream()
                .filter(i -> i.getProductId().equals(testProduct.getId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Cart item for test product not found in order detail"));

        // BUG CONDITION: voucherApplication is null even though cart.voucher_application_id is set in DB
        assertThat(cartItem.getVoucherApplication())
                .as("voucherApplication should NOT be null — cart.voucher_application_id is set in DB")
                .isNotNull();

        assertThat(cartItem.getVoucherApplication().getVoucherCode())
                .as("voucherCode should match the applied voucher")
                .isEqualTo("SAVE10K");

        // originalPrice = discounted price (90,000) + discountAmount (10,000) = 100,000
        assertThat(cartItem.getOriginalPrice())
                .as("originalPrice should equal cart.price + discountAmount = 90000 + 10000 = 100000")
                .isEqualTo(100000);
    }

    /**
     * Test Case 2 — FREE_PRODUCT voucher carry-through
     *
     * Create a FREE_PRODUCT VoucherApplication, create a Cart with voucher_application_id set,
     * call orderService.findById(orderId), assert:
     *   - cartItemResponse.voucherApplication != null
     *   - cartItemResponse.voucherApplication.voucherType == FREE_PRODUCT
     *
     * EXPECTED ON UNFIXED CODE: FAILS — voucherApplication is null despite non-null FK in DB
     */
    @Test
    void freeProductVoucher_carryThroughToOrderDetail_voucherApplicationIsNotNull() {
        // --- Step 1: Create a FREE_PRODUCT VoucherApplication snapshot ---
        VoucherApplication va = new VoucherApplication();
        va.setVoucherCode("FREEGIFT");
        va.setVoucherType(VoucherType.FREE_PRODUCT);
        va.setFreeProductId(freeProduct.getId());
        va.setFreeProductQuantity(1);
        va.setAppliedAt(LocalDateTime.now());
        va = voucherApplicationRepository.save(va);

        // --- Step 2: Create order + cart with voucher_application_id set in DB ---
        Order order = createOrderWithVoucherApplication(va);
        String orderId = order.getId();

        // --- Step 3: Call orderService.findById ---
        OrderDetailResponse detail = orderService.findById(orderId);

        // --- Step 4: Assert voucherApplication is populated ---
        assertThat(detail.getItems()).isNotEmpty();

        CartItemResponse cartItem = detail.getItems().stream()
                .filter(i -> i.getProductId().equals(testProduct.getId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Cart item for test product not found in order detail"));

        // BUG CONDITION: voucherApplication is null even though cart.voucher_application_id is set in DB
        assertThat(cartItem.getVoucherApplication())
                .as("voucherApplication should NOT be null on the originating item — cart.voucher_application_id is set in DB")
                .isNotNull();

        assertThat(cartItem.getVoucherApplication().getVoucherType())
                .as("voucherType should be FREE_PRODUCT")
                .isEqualTo(VoucherType.FREE_PRODUCT);
    }

    /**
     * Test Case 3 — PERCENTAGE DISCOUNT carry-through
     *
     * Create a PERCENTAGE DISCOUNT VoucherApplication (20% of 100,000 = 20,000 off),
     * create a Cart with voucher_application_id set (price=80,000),
     * call orderService.findById(orderId), assert:
     *   - voucherApplication.discountAmount == 20,000
     *   - originalPrice == 100,000
     *
     * EXPECTED ON UNFIXED CODE: FAILS — voucherApplication is null, so discountAmount and originalPrice are null
     */
    @Test
    void percentageDiscountVoucher_carryThroughToOrderDetail_discountAmountAndOriginalPriceCorrect() {
        // --- Step 1: Create a PERCENTAGE DISCOUNT VoucherApplication snapshot ---
        // 20% of 100,000 = 20,000 discount; cart price = 80,000
        VoucherApplication va = new VoucherApplication();
        va.setVoucherCode("PCT20");
        va.setVoucherType(VoucherType.DISCOUNT);
        va.setDiscountType(DiscountType.PERCENTAGE);
        va.setDiscountValue(20);
        va.setDiscountAmount(20000); // floor(100000 * 20 / 100) = 20000
        va.setAppliedAt(LocalDateTime.now());
        va = voucherApplicationRepository.save(va);

        // --- Step 2: Create order + cart with voucher_application_id set in DB ---
        // cart.price = 100,000 - 20,000 = 80,000
        Order order = createOrderWithVoucherApplication(va);
        String orderId = order.getId();

        // --- Step 3: Call orderService.findById ---
        OrderDetailResponse detail = orderService.findById(orderId);

        // --- Step 4: Assert discountAmount and originalPrice ---
        assertThat(detail.getItems()).isNotEmpty();

        CartItemResponse cartItem = detail.getItems().stream()
                .filter(i -> i.getProductId().equals(testProduct.getId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Cart item for test product not found in order detail"));

        // BUG CONDITION: voucherApplication is null, so discountAmount and originalPrice are null
        assertThat(cartItem.getVoucherApplication())
                .as("voucherApplication should NOT be null — cart.voucher_application_id is set in DB")
                .isNotNull();

        assertThat(cartItem.getVoucherApplication().getDiscountAmount())
                .as("discountAmount should be 20000 (20% of 100000)")
                .isEqualTo(20000);

        assertThat(cartItem.getOriginalPrice())
                .as("originalPrice should be 100000 (cart.price 80000 + discountAmount 20000)")
                .isEqualTo(100000);
    }
}
