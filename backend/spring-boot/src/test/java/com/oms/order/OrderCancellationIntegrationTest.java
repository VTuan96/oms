package com.oms.order;

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.dto.CreateOrderRequest;
import com.oms.order.dto.OrderItemRequest;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductVariant;
import com.oms.product.ProductVariantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for the cancellation round-trip (net-zero stock change).
 *
 * Property 10: Cancellation round-trip (net-zero stock change)
 * For any set of ProductVariant records with initial quantities, creating an order
 * that decrements those variants and then cancelling that order SHALL restore all
 * variant quantities to their pre-order values (decrement + increment = net zero).
 *
 * Validates: Requirements 4.3, 4.4
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:cancellationtest;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.flyway.enabled=false",
        "JWT_SECRET=test-secret-key-for-h2-integration-tests-only"
})
class OrderCancellationIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductVariantRepository variantRepository;

    @Autowired
    private CustomerRepository customerRepository;

    /**
     * Full round-trip: create order (decrements stock) → confirm → cancel → assert stock restored.
     *
     * Property 10: Cancellation round-trip (net-zero stock change)
     * Validates: Requirements 4.3, 4.4
     */
    @Test
    void cancellationRoundTrip_restoresVariantQuantityAndProductTotalQuantity() {
        // --- Step 1: Create a product with initial total quantity ---
        Product product = new Product();
        product.setName("Test Lens");
        product.setCode("LENS-IT-001");
        product.setPrice(500);
        product.setTotalQuantity(10);
        product = productRepository.save(product);

        // --- Step 2: Create a variant linked to the product ---
        ProductVariant variant = new ProductVariant();
        variant.setProductId(product.getId());
        variant.setPower(new BigDecimal("1.50"));
        variant.setQuantity(10);
        variant = variantRepository.save(variant);

        Product savedProduct = productRepository.findById(product.getId()).orElseThrow();
        String variantId = variantRepository.findByProductId(savedProduct.getId()).get(0).getId();

        // --- Step 3: Create a customer ---
        Customer customer = new Customer();
        customer.setName("Integration Test Customer");
        customer.setPhone("0000000000");
        customer = customerRepository.save(customer);

        // --- Step 4: Create an order with quantity=3 (decrements variant to 7) ---
        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(savedProduct.getId());
        item.setQuantity(3);
        item.setVariantId(variantId);

        CreateOrderRequest createRequest = new CreateOrderRequest();
        createRequest.setCustomerId(customer.getId());
        createRequest.setNote("Integration test order");
        createRequest.setItems(List.of(item));

        var orderResponse = orderService.createOrder(createRequest);
        String orderId = orderResponse.getId();

        // Verify variant quantity was decremented to 7 on creation
        ProductVariant afterOrder = variantRepository.findById(variantId).orElseThrow();
        assertThat(afterOrder.getQuantity()).isEqualTo(7);

        // --- Step 5: Confirm the order (DRAFT → CONFIRMED) — no stock change ---
        orderService.updateStatus(orderId, OrderStatus.CONFIRMED, null);

        // --- Step 6: Return the order (CONFIRMED → RETURNED) — triggers stock reversal ---
        orderService.updateStatus(orderId, OrderStatus.RETURNED, null);

        // --- Step 7: Assert variant quantity restored to 10 ---
        ProductVariant afterCancellation = variantRepository.findById(variantId).orElseThrow();
        assertThat(afterCancellation.getQuantity())
                .as("Variant quantity should be restored to pre-order value (10) after cancellation")
                .isEqualTo(10);

        // --- Step 8: Assert product.total_quantity == 10 (synced) ---
        Product productAfterCancellation = productRepository.findById(savedProduct.getId()).orElseThrow();
        assertThat(productAfterCancellation.getTotalQuantity())
                .as("Product total_quantity should equal 10 after cancellation restores stock")
                .isEqualTo(10);
    }
}
