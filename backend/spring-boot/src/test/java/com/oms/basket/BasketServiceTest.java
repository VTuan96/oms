package com.oms.basket;

import com.oms.basket.dto.BasketItemResponse;
import com.oms.customer.CustomerRepository;
import com.oms.order.CartRepository;
import com.oms.order.OrderRepository;
import com.oms.order.OrderService;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductVariant;
import com.oms.product.ProductVariantRepository;
import com.oms.user.User;
import com.oms.user.UserRepository;
import com.oms.voucher.VoucherApplicationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasketServiceTest {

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
    private com.oms.product.ProductStockEventRepository productStockEventRepository;

    @Mock
    private com.oms.order.OrderStatusEventRepository orderStatusEventRepository;

    @InjectMocks
    private BasketService basketService;

    private Product product;
    private Basket basket;
    private User user;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId("10101010-1010-1010-1010-101010101010");
        product.setName("Widget");
        product.setCode("WGT-001");
        product.setPrice(1500);

        user = new User();
        user.setId("55555555-5555-5555-5555-555555555555");

        basket = new Basket();
        basket.setId("11111111-1111-1111-1111-111111111111");
        basket.setProductId(product.getId());
        basket.setUserId(user.getId());
    }

    // --- addItem ---

    @Test
    void addItem_existingProduct_savesAndReturnsResponse() {
        when(userRepository.existsById("55555555-5555-5555-5555-555555555555")).thenReturn(true);
        when(productRepository.existsById("10101010-1010-1010-1010-101010101010")).thenReturn(true);
        when(userRepository.findById("55555555-5555-5555-5555-555555555555")).thenReturn(Optional.of(user));
        when(productRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(product));
        when(basketRepository.save(any(Basket.class))).thenReturn(basket);

        BasketItemResponse response = basketService.addItem("55555555-5555-5555-5555-555555555555", "10101010-1010-1010-1010-101010101010", null);

        assertThat(response.getId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.getProductId()).isEqualTo("10101010-1010-1010-1010-101010101010");
        assertThat(response.getProductName()).isEqualTo("Widget");
        assertThat(response.getProductCode()).isEqualTo("WGT-001");
        assertThat(response.getPrice()).isEqualTo(1500);
        verify(basketRepository).save(any(Basket.class));
    }

    @Test
    void addItem_withVariantId_storesVariantOnBasketItem() {
        ProductVariant variant = new ProductVariant();
        variant.setId("77777777-7777-7777-7777-777777777777");
        variant.setPower(new BigDecimal("1.5"));
        variant.setQuantity(20);

        basket.setVariantId(variant.getId());

        when(userRepository.existsById("55555555-5555-5555-5555-555555555555")).thenReturn(true);
        when(productRepository.existsById("10101010-1010-1010-1010-101010101010")).thenReturn(true);
        when(variantRepository.existsById("77777777-7777-7777-7777-777777777777")).thenReturn(true);
        when(userRepository.findById("55555555-5555-5555-5555-555555555555")).thenReturn(Optional.of(user));
        when(productRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(product));
        when(variantRepository.findById("77777777-7777-7777-7777-777777777777")).thenReturn(Optional.of(variant));
        when(basketRepository.save(any(Basket.class))).thenReturn(basket);

        BasketItemResponse response = basketService.addItem("55555555-5555-5555-5555-555555555555", "10101010-1010-1010-1010-101010101010", "77777777-7777-7777-7777-777777777777");

        assertThat(response.getVariantId()).isEqualTo("77777777-7777-7777-7777-777777777777");
        assertThat(response.getPower()).isEqualByComparingTo(new BigDecimal("1.5"));
        assertThat(response.getVariantQuantity()).isEqualTo(20);
    }

    @Test
    void addItem_withNullVariantId_storesNullVariant() {
        when(userRepository.existsById("55555555-5555-5555-5555-555555555555")).thenReturn(true);
        when(productRepository.existsById("10101010-1010-1010-1010-101010101010")).thenReturn(true);
        when(userRepository.findById("55555555-5555-5555-5555-555555555555")).thenReturn(Optional.of(user));
        when(productRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(product));
        when(basketRepository.save(any(Basket.class))).thenReturn(basket);

        BasketItemResponse response = basketService.addItem("55555555-5555-5555-5555-555555555555", "10101010-1010-1010-1010-101010101010", null);

        assertThat(response.getVariantId()).isNull();
        assertThat(response.getPower()).isNull();
        assertThat(response.getVariantQuantity()).isNull();
    }

    @Test
    void addItem_withInvalidVariantId_throws404() {
        when(userRepository.existsById("55555555-5555-5555-5555-555555555555")).thenReturn(true);
        when(productRepository.existsById("10101010-1010-1010-1010-101010101010")).thenReturn(true);
        when(variantRepository.existsById("99999999-9999-9999-9999-999999999999")).thenReturn(false);

        assertThatThrownBy(() -> basketService.addItem("55555555-5555-5555-5555-555555555555", "10101010-1010-1010-1010-101010101010", "99999999-9999-9999-9999-999999999999"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99999999-9999-9999-9999-999999999999");

        verify(basketRepository, never()).save(any());
    }

    @Test
    void addItem_unknownProduct_throwsEntityNotFoundException() {
        when(userRepository.existsById("55555555-5555-5555-5555-555555555555")).thenReturn(true);
        when(productRepository.existsById("99999999-9999-9999-9999-999999999999")).thenReturn(false);

        assertThatThrownBy(() -> basketService.addItem("55555555-5555-5555-5555-555555555555", "99999999-9999-9999-9999-999999999999", null))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99999999-9999-9999-9999-999999999999");

        verify(basketRepository, never()).save(any());
    }

    // --- getItems ---

    @Test
    void getItems_returnsEnrichedItems() {
        when(basketRepository.findByUserId("55555555-5555-5555-5555-555555555555")).thenReturn(List.of(basket));
        when(productRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(product));

        List<BasketItemResponse> items = basketService.getItems("55555555-5555-5555-5555-555555555555");

        assertThat(items).hasSize(1);
        assertThat(items.get(0).getProductName()).isEqualTo("Widget");
        assertThat(items.get(0).getProductCode()).isEqualTo("WGT-001");
    }

    @Test
    void getItems_noItems_returnsEmptyList() {
        when(basketRepository.findByUserId("55555555-5555-5555-5555-555555555555")).thenReturn(List.of());

        List<BasketItemResponse> items = basketService.getItems("55555555-5555-5555-5555-555555555555");

        assertThat(items).isEmpty();
    }

    @Test
    void getItems_productMissing_throwsEntityNotFoundException() {
        Basket basketNoProduct = new Basket();
        basketNoProduct.setId("22222222-2222-2222-2222-222222222222");
        basketNoProduct.setUserId(user.getId());
        // productId intentionally null → findById(null) returns empty

        when(basketRepository.findByUserId("55555555-5555-5555-5555-555555555555")).thenReturn(List.of(basketNoProduct));
        when(productRepository.findById((String) null)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> basketService.getItems("55555555-5555-5555-5555-555555555555"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    // --- removeItem ---

    @Test
    void removeItem_ownBasketItem_deletesIt() {
        when(basketRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(basket));

        basketService.removeItem("55555555-5555-5555-5555-555555555555", "11111111-1111-1111-1111-111111111111");

        verify(basketRepository).delete(basket);
    }

    @Test
    void removeItem_unknownBasketId_throwsEntityNotFoundException() {
        when(basketRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> basketService.removeItem("55555555-5555-5555-5555-555555555555", "99999999-9999-9999-9999-999999999999"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99999999-9999-9999-9999-999999999999");

        verify(basketRepository, never()).delete(any());
    }

    @Test
    void removeItem_differentUserId_throwsEntityNotFoundException() {
        when(basketRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(basket)); // basket.userId = 55555555...

        assertThatThrownBy(() -> basketService.removeItem("99999999-9999-9999-9999-999999999999", "11111111-1111-1111-1111-111111111111")) // different user
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("11111111-1111-1111-1111-111111111111");

        verify(basketRepository, never()).delete(any());
    }

    // --- clearBasket ---

    @Test
    void clearBasket_callsDeleteByUserId() {
        basketService.clearBasket("55555555-5555-5555-5555-555555555555");

        verify(basketRepository).deleteByUserId("55555555-5555-5555-5555-555555555555");
    }

    // --- toResponse ---

    @Test
    void toResponse_mapsAllFields() {
        BasketItemResponse response = basketService.toResponse(basket, product);

        assertThat(response.getId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.getProductId()).isEqualTo("10101010-1010-1010-1010-101010101010");
        assertThat(response.getProductName()).isEqualTo("Widget");
        assertThat(response.getProductCode()).isEqualTo("WGT-001");
        assertThat(response.getPrice()).isEqualTo(1500);
        assertThat(response.getVariantId()).isNull();
        assertThat(response.getPower()).isNull();
        assertThat(response.getVariantQuantity()).isNull();
    }
}
