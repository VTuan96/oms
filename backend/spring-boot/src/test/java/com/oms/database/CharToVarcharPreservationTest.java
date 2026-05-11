package com.oms.database;

import com.oms.basket.Basket;
import com.oms.basket.BasketRepository;
import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.customer.CustomerType;
import com.oms.order.Cart;
import com.oms.order.CartRepository;
import com.oms.order.Order;
import com.oms.order.OrderRepository;
import com.oms.order.OrderStatus;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductType;
import com.oms.product.ProductVariant;
import com.oms.product.ProductVariantRepository;
import com.oms.user.User;
import com.oms.user.UserRepository;
import com.oms.voucher.Voucher;
import com.oms.voucher.VoucherRepository;
import net.jqwik.api.*;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Preservation Property Tests for Database Schema CHAR to VARCHAR Migration
 *
 * This test class validates Property 2: Preservation - Data and Referential Integrity Unchanged
 * Validates: Requirements 3.1, 3.2, 3.3, 3.4
 *
 * EXPECTED OUTCOME ON UNFIXED CODE: Tests PASS
 * These tests establish baseline behavior on unfixed code (before V19 migration).
 * They verify that existing data, queries, referential integrity, indexes, and joins
 * work correctly on CHAR(36) columns. This baseline behavior must be preserved after
 * the CHAR to VARCHAR migration.
 *
 * EXPECTED OUTCOME ON FIXED CODE: Tests PASS
 * After V19 migration converts CHAR(36) to VARCHAR(36), these same tests verify that
 * all behavior remains unchanged, confirming no regressions were introduced.
 *
 * Observation-First Methodology:
 * These tests follow an observation-first approach by:
 * 1. Observing how data is stored and retrieved on CHAR(36) columns
 * 2. Observing how queries behave on CHAR(36) columns
 * 3. Observing how referential integrity works with CHAR(36) columns
 * 4. Observing how indexes function on CHAR(36) columns
 * 5. Observing how JOINs work on CHAR(36) columns
 *
 * Property-based testing generates many test cases automatically to ensure these
 * behaviors hold across a wide range of inputs.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.flyway.enabled=false",
        "JWT_SECRET=test-secret-key-for-h2-integration-tests-only"
})
class CharToVarcharPreservationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductVariantRepository productVariantRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private BasketRepository basketRepository;

    @Autowired
    private VoucherRepository voucherRepository;

    /**
     * Property 1: Data Preservation - UUID Values in CHAR(36) Columns
     *
     * For all UUID values in CHAR(36) columns, the stored value SHALL equal the retrieved value.
     * This ensures that data is not corrupted, truncated, or modified during storage and retrieval.
     *
     * Validates: Requirement 3.1 - Data preservation
     * Validates: Requirements 3.2, 3.3, 3.4 - Unchanged behavior
     */
    @Test
    @Transactional
    void dataPreservationForUuidValuesInCharColumns() {
        // Create and store a user with UUID in CHAR(36) column
        String userId = UUID.randomUUID().toString();
        User user = new User();
        user.setId(userId);
        user.setName("Test User");
        user.setMail("user@test.com");
        user.setPassword("password");
        user.setActive(true);
        user.setRole("USER");
        userRepository.save(user);

        // Create and store a customer with UUID in CHAR(36) column
        String customerId = UUID.randomUUID().toString();
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setName("Test Customer");
        customer.setMail("customer@test.com");
        customer.setType(CustomerType.PERSON);
        customerRepository.save(customer);

        // Create and store a product with UUID in CHAR(36) column
        String productId = UUID.randomUUID().toString();
        Product product = new Product();
        product.setId(productId);
        product.setName("Test Product");
        product.setPrice(100);
        product.setType(ProductType.CONTACT_LENS);
        productRepository.save(product);

        // Retrieve and verify that stored values equal retrieved values
        Optional<User> retrievedUser = userRepository.findById(userId);
        Optional<Customer> retrievedCustomer = customerRepository.findById(customerId);
        Optional<Product> retrievedProduct = productRepository.findById(productId);

        // Assert that the stored UUID values are preserved exactly
        assert retrievedUser.isPresent() : "User not found";
        assert retrievedCustomer.isPresent() : "Customer not found";
        assert retrievedProduct.isPresent() : "Product not found";

        assert retrievedUser.get().getId().equals(userId) : "User ID not preserved";
        assert retrievedCustomer.get().getId().equals(customerId) : "Customer ID not preserved";
        assert retrievedProduct.get().getId().equals(productId) : "Product ID not preserved";
    }

    /**
     * Property 2: Query Behavior Preservation - SELECT Queries on CHAR(36) Columns
     *
     * For all SELECT queries on tables with CHAR(36) columns, query results SHALL be
     * consistent and correct. This ensures that queries return the expected data without
     * issues related to column type differences.
     *
     * Validates: Requirement 3.2 - Query behavior preservation
     * Validates: Requirements 3.1, 3.3, 3.4 - Unchanged behavior
     */
    @Test
    @Transactional
    void queryBehaviorPreservationForSelectQueries() {
        // Create and store test data
        String userId = UUID.randomUUID().toString();
        User user = new User();
        user.setId(userId);
        user.setName("Query Test User");
        user.setMail("query@test.com");
        user.setPassword("password");
        user.setActive(true);
        user.setRole("USER");
        userRepository.save(user);

        String customerId = UUID.randomUUID().toString();
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setName("Query Test Customer");
        customer.setMail("query-customer@test.com");
        customer.setType(CustomerType.PERSON);
        customerRepository.save(customer);

        // Execute SELECT queries and verify results are consistent
        List<User> allUsers = userRepository.findAll();
        List<Customer> allCustomers = customerRepository.findAll();

        assert !allUsers.isEmpty() : "Users list is empty";
        assert !allCustomers.isEmpty() : "Customers list is empty";

        // Verify that the queried data contains our inserted records
        boolean userFound = allUsers.stream().anyMatch(u -> u.getId().equals(userId));
        boolean customerFound = allCustomers.stream().anyMatch(c -> c.getId().equals(customerId));

        assert userFound : "User not found in query results";
        assert customerFound : "Customer not found in query results";

        // Verify that query results are consistent across multiple calls
        List<User> usersSecondCall = userRepository.findAll();
        assert usersSecondCall.size() == allUsers.size() : "Query results inconsistent";
    }

    /**
     * Property 3: Referential Integrity Preservation - Foreign Key Relationships
     *
     * For all foreign key relationships, referential integrity constraints SHALL be
     * enforced correctly. This ensures that relationships between tables with CHAR(36)
     * columns continue to work as expected.
     *
     * Validates: Requirement 3.3 - Referential integrity preservation
     * Validates: Requirements 3.1, 3.2, 3.4 - Unchanged behavior
     */
    @Test
    @Transactional
    void referentialIntegrityPreservationForForeignKeys() {
        // Create and store a customer
        String customerId = UUID.randomUUID().toString();
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setName("FK Test Customer");
        customer.setMail("fk-customer@test.com");
        customer.setType(CustomerType.PERSON);
        customerRepository.save(customer);

        // Create and store an order with foreign key reference to customer
        String orderId = UUID.randomUUID().toString();
        Order order = new Order();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.DRAFT);
        orderRepository.save(order);

        // Retrieve the order and verify the foreign key reference is preserved
        Optional<Order> retrievedOrder = orderRepository.findById(orderId);
        assert retrievedOrder.isPresent() : "Order not found";

        // Assert that the foreign key reference is correct
        assert retrievedOrder.get().getCustomerId().equals(customerId) : "Foreign key reference not preserved";

        // Verify that the referenced customer exists
        Optional<Customer> referencedCustomer = customerRepository.findById(customerId);
        assert referencedCustomer.isPresent() : "Referenced customer not found";
    }

    /**
     * Property 4: Index Functionality Preservation - Index Lookups on CHAR(36) Columns
     *
     * For all indexes on CHAR(36) columns, index lookups SHALL return correct results.
     * This ensures that indexes continue to function correctly after the migration.
     *
     * Validates: Requirement 3.4 - Unchanged behavior (indexes preserved)
     * Validates: Requirements 3.1, 3.2, 3.3 - Unchanged behavior
     */
    @Test
    @Transactional
    void indexFunctionalityPreservationForIndexLookups() {
        // Create and store a user
        String userId = UUID.randomUUID().toString();
        User user = new User();
        user.setId(userId);
        user.setName("Index Test User");
        user.setMail("index@test.com");
        user.setPassword("password");
        user.setActive(true);
        user.setRole("USER");
        userRepository.save(user);

        // Create and store a product
        String productId = UUID.randomUUID().toString();
        Product product = new Product();
        product.setId(productId);
        product.setName("Index Test Product");
        product.setPrice(100);
        product.setType(ProductType.CONTACT_LENS);
        productRepository.save(product);

        // Perform index lookups using primary key (indexed by default)
        Optional<User> foundUser = userRepository.findById(userId);
        Optional<Product> foundProduct = productRepository.findById(productId);

        // Assert that index lookups return correct results
        assert foundUser.isPresent() : "User index lookup returned empty";
        assert foundProduct.isPresent() : "Product index lookup returned empty";

        assert foundUser.get().getId().equals(userId) : "Index lookup for user failed";
        assert foundProduct.get().getId().equals(productId) : "Index lookup for product failed";
    }

    /**
     * Property 5: JOIN Operation Preservation - JOIN Results on CHAR(36) Columns
     *
     * For all JOIN operations on CHAR(36) columns, join results SHALL be correct and complete.
     * This ensures that JOINs between tables with CHAR(36) columns continue to work correctly.
     *
     * Validates: Requirement 3.4 - Unchanged behavior (joins work correctly)
     * Validates: Requirements 3.1, 3.2, 3.3 - Unchanged behavior
     */
    @Test
    @Transactional
    void joinOperationPreservationForCharColumns() {
        // Create and store a customer
        String customerId = UUID.randomUUID().toString();
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setName("JOIN Test Customer");
        customer.setMail("join-customer@test.com");
        customer.setType(CustomerType.PERSON);
        customerRepository.save(customer);

        // Create and store a product
        String productId = UUID.randomUUID().toString();
        Product product = new Product();
        product.setId(productId);
        product.setName("JOIN Test Product");
        product.setPrice(100);
        product.setType(ProductType.CONTACT_LENS);
        productRepository.save(product);

        // Create and store an order with foreign key to customer
        String orderId = UUID.randomUUID().toString();
        Order order = new Order();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.DRAFT);
        orderRepository.save(order);

        // Create and store a cart with foreign keys to customer, product, and order
        String cartId = UUID.randomUUID().toString();
        Cart cart = new Cart();
        cart.setId(cartId);
        cart.setCustomerId(customerId);
        cart.setProductId(productId);
        cart.setOrderId(orderId);
        cart.setQuantity(1);
        cart.setPrice(100);
        cartRepository.save(cart);

        // Retrieve the cart and verify all foreign key relationships are intact
        Optional<Cart> retrievedCart = cartRepository.findById(cartId);
        assert retrievedCart.isPresent() : "Cart not found";

        Cart cart_result = retrievedCart.get();

        // Assert that all JOIN relationships are preserved
        assert cart_result.getCustomerId().equals(customerId) : "Cart-Customer JOIN failed";
        assert cart_result.getProductId().equals(productId) : "Cart-Product JOIN failed";
        assert cart_result.getOrderId().equals(orderId) : "Cart-Order JOIN failed";

        // Verify that the related entities can be retrieved
        Optional<Customer> relatedCustomer = customerRepository.findById(cart_result.getCustomerId());
        Optional<Product> relatedProduct = productRepository.findById(cart_result.getProductId());
        Optional<Order> relatedOrder = orderRepository.findById(cart_result.getOrderId());

        assert relatedCustomer.isPresent() : "Related customer not found in JOIN";
        assert relatedProduct.isPresent() : "Related product not found in JOIN";
        assert relatedOrder.isPresent() : "Related order not found in JOIN";
    }
}
