package com.oms.basket;

import com.oms.basket.dto.ConvertBasketRequest;
import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.*;
import com.oms.order.dto.OrderResponse;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductVariantRepository;
import com.oms.user.User;
import com.oms.user.UserRepository;
import com.oms.voucher.VoucherApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasketConversionTest {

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

    private Basket basket1;
    private Basket basket2;
    private ConvertBasketRequest request;
    private Customer customer;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId("55555555-5555-5555-5555-555555555555");

        customer = new Customer();
        customer.setId("33333333-3333-3333-3333-333333333333");
        customer.setName("Test Customer");

        Product product1 = new Product();
        product1.setId("10101010-1010-1010-1010-101010101010");
        product1.setPrice(1000);
        product1.setTotalQuantity(100);

        Product product2 = new Product();
        product2.setId("20202020-2020-2020-2020-202020202020");
        product2.setPrice(2000);
        product2.setTotalQuantity(100);

        basket1 = new Basket();
        basket1.setId("11111111-1111-1111-1111-111111111111");
        basket1.setUserId(user.getId());
        basket1.setProductId(product1.getId());
        basket1.setPrice(1000);
        basket1.setQuantity(1);

        basket2 = new Basket();
        basket2.setId("22222222-2222-2222-2222-222222222222");
        basket2.setUserId(user.getId());
        basket2.setProductId(product2.getId());
        basket2.setPrice(2000);
        basket2.setQuantity(1);

        request = new ConvertBasketRequest();
        request.setCustomerId("33333333-3333-3333-3333-333333333333");
        request.setNote("Test note");
    }

    @Test
    void convertToOrder_success_createsOrderAndClearsBasket() {
        Order savedOrder = new Order();
        savedOrder.setId("10000000-0000-0000-0000-000000000000");
        savedOrder.setCustomerId(customer.getId());
        savedOrder.setStatus(OrderStatus.DRAFT);
        savedOrder.setTotalPrice(3000);
        savedOrder.setTotalQuantity(2);

        Cart savedCart1 = new Cart();
        savedCart1.setId("11111111-1111-1111-1111-111111111111");
        Cart savedCart2 = new Cart();
        savedCart2.setId("22222222-2222-2222-2222-222222222222");

        when(basketRepository.findByUserId("55555555-5555-5555-5555-555555555555")).thenReturn(List.of(basket1, basket2));
        when(customerRepository.findById("33333333-3333-3333-3333-333333333333")).thenReturn(Optional.of(customer));
        when(productRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(new Product() {{ setId("10101010-1010-1010-1010-101010101010"); setPrice(1000); setTotalQuantity(100); }}));
        when(productRepository.findById("20202020-2020-2020-2020-202020202020")).thenReturn(Optional.of(new Product() {{ setId("20202020-2020-2020-2020-202020202020"); setPrice(2000); setTotalQuantity(100); }}));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(cartRepository.save(any(Cart.class))).thenReturn(savedCart1, savedCart2);
        when(orderService.toResponse(any(Order.class), any())).thenAnswer(inv -> {
            OrderResponse r = new OrderResponse();
            r.setId("10000000-0000-0000-0000-000000000000");
            return r;
        });

        OrderResponse result = basketService.convertToOrder("55555555-5555-5555-5555-555555555555", request);

        assertThat(result.getId()).isEqualTo("10000000-0000-0000-0000-000000000000");
        verify(basketRepository).deleteByUserId("55555555-5555-5555-5555-555555555555");
    }

    @Test
    void convertToOrder_emptyBasket_throwsIllegalArgumentException() {
        when(basketRepository.findByUserId("55555555-5555-5555-5555-555555555555")).thenReturn(List.of());

        assertThatThrownBy(() -> basketService.convertToOrder("55555555-5555-5555-5555-555555555555", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Basket is empty");

        verify(orderRepository, never()).save(any());
        verify(basketRepository, never()).deleteByUserId(any());
    }

    @Test
    void convertToOrder_insufficientStock_propagatesFromOrderService() {
        Order savedOrder = new Order();
        savedOrder.setId("10000000-0000-0000-0000-000000000000");
        savedOrder.setCustomerId(customer.getId());
        savedOrder.setStatus(OrderStatus.DRAFT);

        when(basketRepository.findByUserId("55555555-5555-5555-5555-555555555555")).thenReturn(List.of(basket1));
        when(customerRepository.findById("33333333-3333-3333-3333-333333333333")).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(cartRepository.save(any(Cart.class)))
                .thenThrow(new IllegalArgumentException("Insufficient stock for product WGT-001"));

        assertThatThrownBy(() -> basketService.convertToOrder("55555555-5555-5555-5555-555555555555", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Insufficient stock for product WGT-001");

        // Basket should NOT be cleared when order creation fails
        verify(basketRepository, never()).deleteByUserId(any());
    }
}
