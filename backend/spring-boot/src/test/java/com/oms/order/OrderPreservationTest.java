package com.oms.order;

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.customer.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Preservation Tests for Order Entity - Hibernate Column Mapping Fix
 * 
 * This test validates Property 2: Preservation - Relationship Functionality Unchanged
 * Validates: Requirements 3.1, 3.4, 3.6
 * 
 * EXPECTED OUTCOME ON UNFIXED CODE: Tests PASS
 * This confirms baseline behavior to preserve - relationship operations work correctly
 * 
 * EXPECTED OUTCOME ON FIXED CODE: Tests PASS
 * This confirms no regressions - relationship functionality is preserved after fix
 * 
 * **Validates: Requirements 3.1, 3.4, 3.6**
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.flyway.enabled=false",
        "JWT_SECRET=test-secret-key-for-h2-integration-tests-only"
})
class OrderPreservationTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer();
        testCustomer.setName("Test Customer");
        testCustomer.setPhone("1234567890");
        testCustomer.setMail("test@example.com");
        testCustomer.setAddress("123 Test St");
        testCustomer.setType(CustomerType.PERSON);
        testCustomer = customerRepository.save(testCustomer);
    }

    /**
     * Property: For all valid Order instances with Customer relationships,
     * accessing customerId returns the correct Customer ID
     * 
     * Validates: Requirement 3.1
     */
    @Test
    @Transactional
    void orderCustomerRelationshipReturnsCorrectCustomer() {
        Order order = new Order();
        order.setCustomerId(testCustomer.getId());
        order.setTotalPrice(100);
        order.setTotalQuantity(5);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.DRAFT);
        order.setNote("Test order");
        
        Order savedOrder = orderRepository.save(order);
        Order retrievedOrder = orderRepository.findById(savedOrder.getId()).orElse(null);
        
        assertThat(retrievedOrder).isNotNull();
        assertThat(retrievedOrder.getCustomerId()).isNotNull();
        assertThat(retrievedOrder.getCustomerId()).isEqualTo(testCustomer.getId());

        Customer customer = customerRepository.findById(retrievedOrder.getCustomerId()).orElse(null);
        assertThat(customer).isNotNull();
        assertThat(customer.getName()).isEqualTo(testCustomer.getName());
    }

    /**
     * Property: For all persisted Order instances, the customer_id foreign key
     * is correctly stored and retrievable
     * 
     * Validates: Requirement 3.4
     */
    @Test
    @Transactional
    void orderCustomerForeignKeyCorrectlyStored() {
        Order order = new Order();
        order.setCustomerId(testCustomer.getId());
        order.setTotalPrice(200);
        order.setTotalQuantity(10);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.DRAFT);
        order.setNote("Test order");
        
        Order savedOrder = orderRepository.save(order);
        
        assertThat(savedOrder.getId()).isNotNull();
        assertThat(savedOrder.getCustomerId()).isNotNull();
        assertThat(savedOrder.getCustomerId()).isEqualTo(testCustomer.getId());
    }

    /**
     * Property: For all queries using relationships, results are consistent and correct
     * 
     * Validates: Requirement 3.6
     */
    @Test
    @Transactional
    void orderQueryByCustomerRelationshipReturnsCorrectResults() {
        Order order1 = new Order();
        order1.setCustomerId(testCustomer.getId());
        order1.setTotalPrice(100);
        order1.setTotalQuantity(5);
        order1.setCreatedAt(LocalDateTime.now());
        order1.setStatus(OrderStatus.DRAFT);
        order1.setNote("Test order 1");
        orderRepository.save(order1);
        
        Order order2 = new Order();
        order2.setCustomerId(testCustomer.getId());
        order2.setTotalPrice(200);
        order2.setTotalQuantity(10);
        order2.setCreatedAt(LocalDateTime.now());
        order2.setStatus(OrderStatus.DRAFT);
        order2.setNote("Test order 2");
        orderRepository.save(order2);
        
        java.util.List<Order> orders = orderRepository.findAll();
        java.util.List<Order> customerOrders = orders.stream()
                .filter(o -> o.getCustomerId() != null && o.getCustomerId().equals(testCustomer.getId()))
                .toList();
        
        assertThat(customerOrders).isNotEmpty();
        assertThat(customerOrders).allMatch(o -> o.getCustomerId().equals(testCustomer.getId()));
    }

    /**
     * Property: For all valid Order instances, loading customer by customerId
     * works correctly in transactional contexts
     * 
     * Validates: Requirement 3.1
     */
    @Test
    @Transactional
    void orderLazyLoadingWorksCorrectly() {
        Order order = new Order();
        order.setCustomerId(testCustomer.getId());
        order.setTotalPrice(150);
        order.setTotalQuantity(7);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.DRAFT);
        order.setNote("Test order");
        
        Order savedOrder = orderRepository.save(order);
        String orderId = savedOrder.getId();
        
        Order retrievedOrder = orderRepository.findById(orderId).orElse(null);
        assertThat(retrievedOrder).isNotNull();
        
        Customer customer = customerRepository.findById(retrievedOrder.getCustomerId()).orElse(null);
        assertThat(customer).isNotNull();
        assertThat(customer.getId()).isEqualTo(testCustomer.getId());
        assertThat(customer.getName()).isEqualTo(testCustomer.getName());
    }

    /**
     * Property: For all valid Order instances, non-relationship fields
     * continue to work correctly
     * 
     * Validates: Requirement 3.1
     */
    @Test
    @Transactional
    void orderNonRelationshipFieldsPreserved() {
        Order order = new Order();
        order.setCustomerId(testCustomer.getId());
        order.setTotalPrice(300);
        order.setTotalQuantity(15);
        LocalDateTime now = LocalDateTime.now();
        order.setCreatedAt(now);
        order.setStatus(OrderStatus.DRAFT);
        order.setNote("Test note");
        
        Order savedOrder = orderRepository.save(order);
        Order retrievedOrder = orderRepository.findById(savedOrder.getId()).orElse(null);
        
        assertThat(retrievedOrder).isNotNull();
        assertThat(retrievedOrder.getTotalPrice()).isEqualTo(300);
        assertThat(retrievedOrder.getTotalQuantity()).isEqualTo(15);
        assertThat(retrievedOrder.getCreatedAt()).isNotNull();
        assertThat(retrievedOrder.getStatus()).isEqualTo(OrderStatus.DRAFT);
        assertThat(retrievedOrder.getNote()).isEqualTo("Test note");
    }
}
