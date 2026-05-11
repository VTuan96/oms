package com.oms.order;

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Preservation Tests for Cart Entity - Hibernate Column Mapping Fix
 * 
 * This test validates Property 2: Preservation - Relationship Functionality Unchanged
 * Validates: Requirements 3.2, 3.5, 3.7
 * 
 * EXPECTED OUTCOME ON UNFIXED CODE: Tests PASS
 * This confirms baseline behavior to preserve - cart operations work correctly
 * 
 * EXPECTED OUTCOME ON FIXED CODE: Tests PASS
 * This confirms no regressions - cart functionality is preserved after fix
 * 
 * **Validates: Requirements 3.2, 3.5, 3.7**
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
class CartPreservationTest {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    /**
     * Property: For all valid Cart instances, basic persistence works correctly
     * 
     * Validates: Requirement 3.2
     */
    @Test
    @Transactional
    void cartBasicPersistenceWorks() {
        Customer customer = new Customer();
        customer.setName("Test Customer");
        customer = customerRepository.save(customer);

        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(100);
        product = productRepository.save(product);

        Cart cart = new Cart();
        cart.setCustomerId(customer.getId());
        cart.setProductId(product.getId());
        cart.setPrice(100);
        cart.setQuantity(5);
        cart.setCreatedAt(LocalDateTime.now());
        cart.setNote("Test cart");
        
        Cart savedCart = cartRepository.save(cart);
        Cart retrievedCart = cartRepository.findById(savedCart.getId()).orElse(null);
        
        assertThat(retrievedCart).isNotNull();
        assertThat(retrievedCart.getCustomerId()).isNotNull();
        assertThat(retrievedCart.getCustomerId()).isEqualTo(customer.getId());
        assertThat(retrievedCart.getProductId()).isNotNull();
        assertThat(retrievedCart.getProductId()).isEqualTo(product.getId());
        assertThat(retrievedCart.getPrice()).isEqualTo(100);
        assertThat(retrievedCart.getQuantity()).isEqualTo(5);
    }

    /**
     * Property: For all persisted Cart instances, foreign key fields
     * are correctly stored and retrievable
     * 
     * Validates: Requirement 3.5
     */
    @Test
    @Transactional
    void cartForeignKeyFieldsCorrectlyStored() {
        Customer customer = new Customer();
        customer.setName("Customer 10");
        customer = customerRepository.save(customer);

        Product product = new Product();
        product.setName("Product 20");
        product.setPrice(500);
        product = productRepository.save(product);

        Cart cart = new Cart();
        cart.setCustomerId(customer.getId());
        cart.setProductId(product.getId());
        cart.setPrice(500);
        cart.setQuantity(2);
        cart.setCreatedAt(LocalDateTime.now());
        cart.setNote("Test cart");
        
        Cart savedCart = cartRepository.save(cart);
        
        assertThat(savedCart.getId()).isNotNull();
        assertThat(savedCart.getCustomerId()).isNotNull();
        assertThat(savedCart.getCustomerId()).isEqualTo(customer.getId());
        assertThat(savedCart.getProductId()).isNotNull();
        assertThat(savedCart.getProductId()).isEqualTo(product.getId());
    }

    /**
     * Property: For all queries on Cart, results are consistent and correct
     * 
     * Validates: Requirement 3.7
     */
    @Test
    @Transactional
    void cartQueryResultsAreConsistent() {
        Customer customer = new Customer();
        customer.setName("Customer 5");
        customer = customerRepository.save(customer);
        
        final Customer finalCustomer = customer;

        Product product1 = new Product();
        product1.setName("Product 1");
        product1.setPrice(100);
        product1 = productRepository.save(product1);

        Product product2 = new Product();
        product2.setName("Product 2");
        product2.setPrice(150);
        product2 = productRepository.save(product2);

        Cart cart1 = new Cart();
        cart1.setCustomerId(finalCustomer.getId());
        cart1.setProductId(product1.getId());
        cart1.setPrice(100);
        cart1.setQuantity(1);
        cart1.setCreatedAt(LocalDateTime.now());
        cart1.setNote("Test cart 1");
        cartRepository.save(cart1);
        
        Cart cart2 = new Cart();
        cart2.setCustomerId(finalCustomer.getId());
        cart2.setProductId(product2.getId());
        cart2.setPrice(150);
        cart2.setQuantity(2);
        cart2.setCreatedAt(LocalDateTime.now());
        cart2.setNote("Test cart 2");
        cartRepository.save(cart2);
        
        java.util.List<Cart> carts = cartRepository.findAll();
        java.util.List<Cart> customerCarts = carts.stream()
                .filter(c -> c.getCustomerId() != null && c.getCustomerId().equals(finalCustomer.getId()))
                .toList();
        
        assertThat(customerCarts).isNotEmpty();
        assertThat(customerCarts).allMatch(c -> c.getCustomerId().equals(finalCustomer.getId()));
    }

    /**
     * Property: For all valid Cart instances, non-foreign-key fields
     * continue to work correctly
     * 
     * Validates: Requirement 3.2
     */
    @Test
    @Transactional
    void cartNonForeignKeyFieldsPreserved() {
        Customer customer = new Customer();
        customer.setName("Test Customer");
        customer = customerRepository.save(customer);

        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(250);
        product = productRepository.save(product);

        Cart cart = new Cart();
        cart.setCustomerId(customer.getId());
        cart.setProductId(product.getId());
        cart.setPrice(250);
        cart.setQuantity(8);
        cart.setCreatedAt(LocalDateTime.now());
        cart.setNote("Test note");
        
        Cart savedCart = cartRepository.save(cart);
        Cart retrievedCart = cartRepository.findById(savedCart.getId()).orElse(null);
        
        assertThat(retrievedCart).isNotNull();
        assertThat(retrievedCart.getPrice()).isEqualTo(250);
        assertThat(retrievedCart.getQuantity()).isEqualTo(8);
        assertThat(retrievedCart.getCreatedAt()).isNotNull();
        assertThat(retrievedCart.getNote()).isEqualTo("Test note");
    }

    /**
     * Property: For all valid Cart instances, quantity field defaults work correctly
     * 
     * Validates: Requirement 3.2
     */
    @Test
    @Transactional
    void cartQuantityDefaultWorks() {
        Customer customer = new Customer();
        customer.setName("Test Customer");
        customer = customerRepository.save(customer);

        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(100);
        product = productRepository.save(product);

        Cart cart = new Cart();
        cart.setCustomerId(customer.getId());
        cart.setProductId(product.getId());
        cart.setPrice(100);
        // quantity not set, should default to 1
        cart.setCreatedAt(LocalDateTime.now());
        cart.setNote("Test cart");
        
        Cart savedCart = cartRepository.save(cart);
        Cart retrievedCart = cartRepository.findById(savedCart.getId()).orElse(null);
        
        assertThat(retrievedCart).isNotNull();
        assertThat(retrievedCart.getQuantity()).isEqualTo(1);
    }
}
