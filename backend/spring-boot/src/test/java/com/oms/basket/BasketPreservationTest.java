package com.oms.basket;

import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.user.User;
import com.oms.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Preservation Tests for Basket Entity - Hibernate Column Mapping Fix
 * 
 * This test validates Property 2: Preservation - Relationship Functionality Unchanged
 * Validates: Requirements 3.3
 * 
 * EXPECTED OUTCOME ON UNFIXED CODE: Tests PASS
 * This confirms baseline behavior to preserve - basket operations work correctly
 * 
 * EXPECTED OUTCOME ON FIXED CODE: Tests PASS
 * This confirms no regressions - basket functionality is preserved after fix
 * 
 * **Validates: Requirements 3.3**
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
class BasketPreservationTest {

    @Autowired
    private BasketRepository basketRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Property: For all valid Basket instances, basic persistence works correctly
     * 
     * Validates: Requirement 3.3
     */
    @Test
    @Transactional
    void basketBasicPersistenceWorks() {
        Product product = new Product();
        product.setName("Test Product");
        product.setCode("CODE-" + System.nanoTime());
        product.setPrice(100);
        product = productRepository.save(product);

        User user = new User();
        user.setName("testuser");
        user.setMail("test@example.com");
        user.setPassword("password");
        user = userRepository.save(user);

        Basket basket = new Basket();
        basket.setProductId(product.getId());
        basket.setUserId(user.getId());

        Basket savedBasket = basketRepository.save(basket);
        Basket retrievedBasket = basketRepository.findById(savedBasket.getId()).orElse(null);

        assertThat(retrievedBasket).isNotNull();
        assertThat(retrievedBasket.getProductId()).isNotNull();
        assertThat(retrievedBasket.getProductId()).isEqualTo(product.getId());
        assertThat(retrievedBasket.getUserId()).isNotNull();
        assertThat(retrievedBasket.getUserId()).isEqualTo(user.getId());
    }

    /**
     * Property: For all persisted Basket instances, foreign key fields
     * are correctly stored and retrievable
     * 
     * Validates: Requirement 3.3
     */
    @Test
    @Transactional
    void basketForeignKeyFieldsCorrectlyStored() {
        Product product = new Product();
        product.setName("Product 10");
        product.setCode("CODE-" + System.nanoTime());
        product.setPrice(100);
        product = productRepository.save(product);

        User user = new User();
        user.setName("user20");
        user.setMail("user20@example.com");
        user.setPassword("password");
        user = userRepository.save(user);

        Basket basket = new Basket();
        basket.setProductId(product.getId());
        basket.setUserId(user.getId());

        Basket savedBasket = basketRepository.save(basket);

        assertThat(savedBasket.getId()).isNotNull();
        assertThat(savedBasket.getProductId()).isNotNull();
        assertThat(savedBasket.getProductId()).isEqualTo(product.getId());
        assertThat(savedBasket.getUserId()).isNotNull();
        assertThat(savedBasket.getUserId()).isEqualTo(user.getId());
    }

    /**
     * Property: For all queries on Basket, results are consistent and correct
     * 
     * Validates: Requirement 3.3
     */
    @Test
    @Transactional
    void basketQueryResultsAreConsistent() {
        User user = new User();
        user.setName("user5");
        user.setMail("user5@example.com");
        user.setPassword("password");
        user = userRepository.save(user);

        final String finalUserId = user.getId();

        Product product1 = new Product();
        product1.setName("Product 1");
        product1.setCode("CODE-P1-" + System.nanoTime());
        product1.setPrice(100);
        product1 = productRepository.save(product1);

        Product product2 = new Product();
        product2.setName("Product 2");
        product2.setCode("CODE-P2-" + System.nanoTime());
        product2.setPrice(200);
        product2 = productRepository.save(product2);

        Basket basket1 = new Basket();
        basket1.setProductId(product1.getId());
        basket1.setUserId(finalUserId);
        basketRepository.save(basket1);

        Basket basket2 = new Basket();
        basket2.setProductId(product2.getId());
        basket2.setUserId(finalUserId);
        basketRepository.save(basket2);

        java.util.List<Basket> baskets = basketRepository.findAll();
        java.util.List<Basket> userBaskets = baskets.stream()
                .filter(b -> b.getUserId() != null && b.getUserId().equals(finalUserId))
                .toList();

        assertThat(userBaskets).isNotEmpty();
        assertThat(userBaskets).allMatch(b -> b.getUserId().equals(finalUserId));
    }

    /**
     * Property: For all valid Basket instances with different products and users,
     * relationships are correctly isolated
     * 
     * Validates: Requirement 3.3
     */
    @Test
    @Transactional
    void basketForeignKeyFieldsAreCorrectlyIsolated() {
        Product product1 = new Product();
        product1.setName("Product 1");
        product1.setCode("CODE-ISO-P1-" + System.nanoTime());
        product1.setPrice(100);
        product1 = productRepository.save(product1);

        Product product2 = new Product();
        product2.setName("Product 2");
        product2.setCode("CODE-ISO-P2-" + System.nanoTime());
        product2.setPrice(200);
        product2 = productRepository.save(product2);

        User user1 = new User();
        user1.setName("user1");
        user1.setMail("user1@example.com");
        user1.setPassword("password");
        user1 = userRepository.save(user1);

        User user2 = new User();
        user2.setName("user2");
        user2.setMail("user2@example.com");
        user2.setPassword("password");
        user2 = userRepository.save(user2);

        Basket basket1 = new Basket();
        basket1.setProductId(product1.getId());
        basket1.setUserId(user1.getId());
        Basket savedBasket1 = basketRepository.save(basket1);

        Basket basket2 = new Basket();
        basket2.setProductId(product2.getId());
        basket2.setUserId(user2.getId());
        Basket savedBasket2 = basketRepository.save(basket2);

        Basket retrievedBasket1 = basketRepository.findById(savedBasket1.getId()).orElse(null);
        Basket retrievedBasket2 = basketRepository.findById(savedBasket2.getId()).orElse(null);

        assertThat(retrievedBasket1).isNotNull();
        assertThat(retrievedBasket2).isNotNull();

        assertThat(retrievedBasket1.getProductId()).isEqualTo(product1.getId());
        assertThat(retrievedBasket1.getUserId()).isEqualTo(user1.getId());

        assertThat(retrievedBasket2.getProductId()).isEqualTo(product2.getId());
        assertThat(retrievedBasket2.getUserId()).isEqualTo(user2.getId());
    }

    /**
     * Property: For all valid Basket instances, multiple baskets can be created
     * and retrieved independently
     * 
     * Validates: Requirement 3.3
     */
    @Test
    @Transactional
    void basketMultipleInstancesIndependent() {
        Product product1 = new Product();
        product1.setName("Product 1");
        product1.setCode("CODE-MI-P1-" + System.nanoTime());
        product1.setPrice(100);
        product1 = productRepository.save(product1);

        Product product2 = new Product();
        product2.setName("Product 2");
        product2.setCode("CODE-MI-P2-" + System.nanoTime());
        product2.setPrice(200);
        product2 = productRepository.save(product2);

        User user1 = new User();
        user1.setName("user1mi");
        user1.setMail("user1mi@example.com");
        user1.setPassword("password");
        user1 = userRepository.save(user1);

        User user2 = new User();
        user2.setName("user2mi");
        user2.setMail("user2mi@example.com");
        user2.setPassword("password");
        user2 = userRepository.save(user2);

        Basket basket1 = new Basket();
        basket1.setProductId(product1.getId());
        basket1.setUserId(user1.getId());
        Basket savedBasket1 = basketRepository.save(basket1);

        Basket basket2 = new Basket();
        basket2.setProductId(product2.getId());
        basket2.setUserId(user2.getId());
        Basket savedBasket2 = basketRepository.save(basket2);

        Basket retrievedBasket1 = basketRepository.findById(savedBasket1.getId()).orElse(null);
        Basket retrievedBasket2 = basketRepository.findById(savedBasket2.getId()).orElse(null);

        assertThat(retrievedBasket1).isNotNull();
        assertThat(retrievedBasket2).isNotNull();
        assertThat(retrievedBasket1.getId()).isNotEqualTo(retrievedBasket2.getId());
        assertThat(retrievedBasket1.getProductId()).isNotEqualTo(retrievedBasket2.getProductId());
        assertThat(retrievedBasket1.getUserId()).isNotEqualTo(retrievedBasket2.getUserId());
    }
}
