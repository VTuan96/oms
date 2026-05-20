package com.oms.order;

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.dto.CartItemResponse;
import com.oms.order.dto.OrderDetailResponse;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.voucher.DiscountType;
import com.oms.voucher.VoucherApplication;
import com.oms.voucher.VoucherApplicationRepository;
import com.oms.voucher.VoucherType;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Preservation Property Tests — Orders Without Vouchers Unaffected
 *
 * Property 2: Preservation — Orders Without Vouchers Unaffected
 *
 * IMPORTANT: Follow observation-first methodology.
 * These tests MUST PASS on UNFIXED code — they confirm baseline behavior to preserve.
 *
 * GOAL: Verify that for all Cart items where voucher_application_id is null in the DB,
 * the OrderService.findById returns CartItemResponse with voucherApplication: null
 * and originalPrice: null — both before and after the fix.
 *
 * EXPECTED OUTCOME ON UNFIXED CODE: Tests PASS (confirms baseline)
 * EXPECTED OUTCOME ON FIXED CODE: Tests PASS (confirms no regressions)
 *
 * **Validates: Requirements 3.1, 3.2**
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:voucherpreservationtest;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.flyway.enabled=false",
        "JWT_SECRET=test-secret-key-for-h2-integration-tests-only",
        "spring.jpa.open-in-view=true"
})
class VoucherOrderDetailPreservationTest {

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

    private Customer testCustomer;
    private Product testProduct;

    @BeforeEach
    @Transactional
    void setUp() {
        testCustomer = new Customer();
        testCustomer.setName("Preservation Test Customer");
        testCustomer.setPhone("0900-PRSV-" + System.nanoTime());
        testCustomer = customerRepository.save(testCustomer);

        testProduct = new Product();
        testProduct.setName("Preservation Product");
        testProduct.setCode("PRSV-" + System.nanoTime());
        testProduct.setPrice(100000);
        testProduct.setTotalQuantity(200);
        testProduct = productRepository.save(testProduct);
    }

    // -------------------------------------------------------------------------
    // Integration Test 1: No-Voucher Order Preservation
    //
    // Convert a basket without any voucher to an order, call findById,
    // assert all items have voucherApplication: null and originalPrice: null.
    //
    // **Validates: Requirements 3.1, 3.2**
    // -------------------------------------------------------------------------

    /**
     * No-voucher order: all cart items have voucher_application_id IS NULL.
     * orderService.findById must return voucherApplication: null and originalPrice: null
     * for every item.
     *
     * EXPECTED ON UNFIXED CODE: PASSES — no-voucher items are unaffected by the bug.
     * EXPECTED ON FIXED CODE: PASSES — preservation is maintained.
     *
     * **Validates: Requirements 3.1, 3.2**
     */
    @Test
    @Transactional
    void noVoucherOrder_allItemsHaveNullVoucherApplicationAndNullOriginalPrice() {
        // Create order with no voucher
        Order order = new Order();
        order.setCustomerId(testCustomer.getId());
        order.setStatus(OrderStatus.DRAFT);
        order.setTotalPrice(100000);
        order.setTotalQuantity(1);
        order.setCreatedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        Cart cart = new Cart();
        cart.setOrderId(order.getId());
        cart.setCustomerId(testCustomer.getId());
        cart.setProductId(testProduct.getId());
        cart.setPrice(100000);
        cart.setQuantity(1);
        cart.setCreatedAt(LocalDateTime.now());
        cart.setVoucherApplicationId(null); // explicitly no voucher
        cartRepository.save(cart);

        // Call orderService.findById
        OrderDetailResponse detail = orderService.findById(order.getId());

        assertThat(detail.getItems()).isNotEmpty();

        for (CartItemResponse item : detail.getItems()) {
            assertThat(item.getVoucherApplication())
                    .as("voucherApplication MUST be null for no-voucher cart item (id=%s)", item.getId())
                    .isNull();
            assertThat(item.getOriginalPrice())
                    .as("originalPrice MUST be null for no-voucher cart item (id=%s)", item.getId())
                    .isNull();
        }
    }

    // -------------------------------------------------------------------------
    // Integration Test 2: Mixed Order — Items With and Without Vouchers
    //
    // Some items have vouchers (voucher_application_id non-null),
    // some do not (null). Assert that items WITHOUT vouchers always have
    // voucherApplication: null and originalPrice: null.
    //
    // NOTE: Items WITH vouchers may have null voucherApplication on unfixed code
    // (that's the bug being fixed). This test focuses only on the no-voucher items.
    //
    // **Validates: Requirements 3.1, 3.2**
    // -------------------------------------------------------------------------

    /**
     * Mixed order: one item with a DISCOUNT voucher, one item without any voucher.
     * Assert that the no-voucher item always has voucherApplication: null and originalPrice: null.
     *
     * The voucher item may have null voucherApplication on unfixed code — that's acceptable here.
     * This test focuses on preservation: the no-voucher item must not be affected.
     *
     * EXPECTED ON UNFIXED CODE: PASSES — no-voucher items are unaffected by the bug.
     * EXPECTED ON FIXED CODE: PASSES — preservation is maintained.
     *
     * **Validates: Requirements 3.1, 3.2**
     */
    @Test
    @Transactional
    void mixedOrder_noVoucherItemsAlwaysHaveNullVoucherApplication() {
        // Create a second product for the no-voucher item
        Product plainProduct = new Product();
        plainProduct.setName("Plain Product");
        plainProduct.setCode("PPROD-" + System.nanoTime());
        plainProduct.setPrice(50000);
        plainProduct.setTotalQuantity(50);
        plainProduct = productRepository.save(plainProduct);

        // Create a VoucherApplication for the first item
        VoucherApplication va = new VoucherApplication();
        va.setVoucherCode("MIXED10K");
        va.setVoucherType(VoucherType.DISCOUNT);
        va.setDiscountType(DiscountType.FIXED);
        va.setDiscountValue(10000);
        va.setDiscountAmount(10000);
        va.setAppliedAt(LocalDateTime.now());
        va = voucherApplicationRepository.save(va);

        // Create order
        Order order = new Order();
        order.setCustomerId(testCustomer.getId());
        order.setStatus(OrderStatus.DRAFT);
        order.setTotalPrice(140000); // (100000 - 10000) + 50000
        order.setTotalQuantity(2);
        order.setCreatedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        // Cart item 1: WITH voucher (voucher_application_id non-null)
        Cart cartWithVoucher = new Cart();
        cartWithVoucher.setOrderId(order.getId());
        cartWithVoucher.setCustomerId(testCustomer.getId());
        cartWithVoucher.setProductId(testProduct.getId());
        cartWithVoucher.setPrice(90000); // 100000 - 10000
        cartWithVoucher.setQuantity(1);
        cartWithVoucher.setCreatedAt(LocalDateTime.now());
        cartWithVoucher.setVoucherApplicationId(va.getId());
        cartWithVoucher = cartRepository.save(cartWithVoucher);

        // Link VA back to cart
        va.setCartItemId(cartWithVoucher.getId());
        voucherApplicationRepository.save(va);

        // Cart item 2: WITHOUT voucher (voucher_application_id IS NULL)
        Cart cartNoVoucher = new Cart();
        cartNoVoucher.setOrderId(order.getId());
        cartNoVoucher.setCustomerId(testCustomer.getId());
        cartNoVoucher.setProductId(plainProduct.getId());
        cartNoVoucher.setPrice(50000);
        cartNoVoucher.setQuantity(1);
        cartNoVoucher.setCreatedAt(LocalDateTime.now());
        cartNoVoucher.setVoucherApplicationId(null); // explicitly null
        cartRepository.save(cartNoVoucher);

        // Call orderService.findById
        OrderDetailResponse detail = orderService.findById(order.getId());

        assertThat(detail.getItems()).hasSize(2);

        // Assert: the no-voucher item has null voucherApplication and null originalPrice
        final String plainProductId = plainProduct.getId();
        CartItemResponse plainItem = detail.getItems().stream()
                .filter(i -> i.getProductId().equals(plainProductId))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Plain (no-voucher) cart item not found in order detail"));

        assertThat(plainItem.getVoucherApplication())
                .as("No-voucher item MUST have voucherApplication: null in a mixed order")
                .isNull();

        assertThat(plainItem.getOriginalPrice())
                .as("No-voucher item MUST have originalPrice: null in a mixed order")
                .isNull();
    }

    // -------------------------------------------------------------------------
    // Property-Based Test: toCartItemResponse mapping with null voucherApplication
    //
    // Uses jqwik to generate random prices and quantities and verify that
    // the mapping logic always produces null voucherApplication and null originalPrice
    // when the Cart has no voucher.
    //
    // This is a unit-level property test that creates a minimal OrderService
    // with mocked dependencies to test the mapping logic without Spring context.
    //
    // **Validates: Requirements 3.1, 3.2**
    // -------------------------------------------------------------------------

    /**
     * Property: For any cart item with no voucher (voucherApplication IS NULL),
     * toCartItemResponse always returns voucherApplication: null and originalPrice: null,
     * regardless of price and quantity values.
     *
     * Uses jqwik to generate random prices and quantities to confirm this holds universally.
     *
     * EXPECTED ON UNFIXED CODE: PASSES — the mapping logic correctly handles null voucherApplication.
     * EXPECTED ON FIXED CODE: PASSES — preservation is maintained.
     *
     * **Validates: Requirements 3.1, 3.2**
     */
    @Property(tries = 50)
    void noVoucherCart_toCartItemResponse_alwaysReturnsNullVoucherApplicationAndNullOriginalPrice(
            @ForAll @IntRange(min = 1000, max = 10_000_000) int price,
            @ForAll @IntRange(min = 1, max = 100) int quantity
    ) throws Exception {
        // Create a standalone OrderService with mocked dependencies for unit-level property testing.
        // jqwik runs @Property tests outside the Spring context, so we cannot use @Autowired here.
        com.oms.order.OrderRepository mockOrderRepo = org.mockito.Mockito.mock(com.oms.order.OrderRepository.class);
        com.oms.order.CartRepository mockCartRepo = org.mockito.Mockito.mock(com.oms.order.CartRepository.class);
        com.oms.customer.CustomerRepository mockCustomerRepo = org.mockito.Mockito.mock(com.oms.customer.CustomerRepository.class);
        com.oms.product.ProductRepository mockProductRepo = org.mockito.Mockito.mock(com.oms.product.ProductRepository.class);
        com.oms.product.ProductVariantRepository mockVariantRepo = org.mockito.Mockito.mock(com.oms.product.ProductVariantRepository.class);
        com.oms.product.ProductService mockProductService = org.mockito.Mockito.mock(com.oms.product.ProductService.class);
        com.oms.voucher.VoucherService mockVoucherService = org.mockito.Mockito.mock(com.oms.voucher.VoucherService.class);
        com.oms.voucher.VoucherApplicationRepository mockVaRepo = org.mockito.Mockito.mock(com.oms.voucher.VoucherApplicationRepository.class);

        com.oms.order.OrderStatusEventRepository mockStatusEventRepo = org.mockito.Mockito.mock(com.oms.order.OrderStatusEventRepository.class);
        com.oms.product.ProductStockEventRepository mockStockEventRepo = org.mockito.Mockito.mock(com.oms.product.ProductStockEventRepository.class);
        com.oms.loyalty.LoyaltyService mockLoyaltyService = org.mockito.Mockito.mock(com.oms.loyalty.LoyaltyService.class);

        OrderService standaloneService = new OrderService(
                mockOrderRepo, mockCartRepo, mockCustomerRepo, mockProductRepo,
                mockVariantRepo, mockProductService, mockVoucherService, mockVaRepo,
                mockStatusEventRepo, mockStockEventRepo, mockLoyaltyService);

        // Build a minimal Cart with null voucherApplicationId
        Product product = new Product();
        product.setId("11111111-1111-1111-1111-111111111111");
        product.setName("Test Product");
        product.setCode("TEST-001");
        product.setPrice(price);
        product.setTotalQuantity(quantity + 10);

        org.mockito.Mockito.when(mockProductRepo.findById("11111111-1111-1111-1111-111111111111"))
                .thenReturn(Optional.of(product));

        Cart cart = new Cart();
        cart.setId("11111111-1111-1111-1111-111111111111");
        cart.setProductId(product.getId());
        cart.setPrice(price);
        cart.setQuantity(quantity);
        cart.setVoucherApplicationId(null); // no voucher

        // Access private toCartItemResponse via reflection
        Method method = OrderService.class.getDeclaredMethod("toCartItemResponse", Cart.class);
        method.setAccessible(true);
        CartItemResponse result = (CartItemResponse) method.invoke(standaloneService, cart);

        assertThat(result.getVoucherApplication())
                .as("voucherApplication MUST be null when cart has no voucher (price=%d, qty=%d)", price, quantity)
                .isNull();

        assertThat(result.getOriginalPrice())
                .as("originalPrice MUST be null when cart has no voucher (price=%d, qty=%d)", price, quantity)
                .isNull();
    }
}
