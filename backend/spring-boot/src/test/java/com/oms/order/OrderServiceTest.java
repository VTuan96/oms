package com.oms.order;

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.dto.CreateOrderRequest;
import com.oms.order.dto.OrderItemRequest;
import com.oms.order.dto.OrderResponse;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductService;
import com.oms.product.ProductStockEventRepository;
import com.oms.product.ProductVariantRepository;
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
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductVariantRepository variantRepository;

    @Mock
    private ProductService productService;

    @Mock
    private com.oms.voucher.VoucherService voucherService;

    @Mock
    private VoucherApplicationRepository voucherApplicationRepository;

    @Mock
    private OrderStatusEventRepository orderStatusEventRepository;

    @Mock
    private ProductStockEventRepository productStockEventRepository;

    @InjectMocks
    private OrderService orderService;

    private Product product;
    private Customer customer;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId("11111111-1111-1111-1111-111111111111");
        product.setName("Widget");
        product.setCode("WGT-001");
        product.setPrice(1000);
        product.setTotalQuantity(100);

        customer = new Customer();
        customer.setId("10101010-1010-1010-1010-101010101010");
        customer.setName("Test Customer");
    }

    @Test
    void createOrder_validRequest_returnsOrderResponse() {
        OrderItemRequest item = new OrderItemRequest();
        item.setProductId("11111111-1111-1111-1111-111111111111");
        item.setQuantity(3);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId("10101010-1010-1010-1010-101010101010");
        request.setNote("Test order");
        request.setItems(List.of(item));

        Order savedOrder = new Order();
        savedOrder.setId("10000000-0000-0000-0000-000000000000");
        savedOrder.setCustomerId("10101010-1010-1010-1010-101010101010");
        savedOrder.setTotalPrice(3000);
        savedOrder.setTotalQuantity(3);
        savedOrder.setNote("Test order");
        savedOrder.setStatus(OrderStatus.DRAFT);

        when(productRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(product));
        when(customerRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(customer));
        when(customerRepository.existsById("10101010-1010-1010-1010-101010101010")).thenReturn(true);
        when(productRepository.existsById("11111111-1111-1111-1111-111111111111")).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> {
            Cart c = inv.getArgument(0);
            c.setId("11111111-1111-1111-1111-111111111111");
            return c;
        });
        when(customerRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(customer));

        OrderResponse response = orderService.createOrder(request);

        assertThat(response.getId()).isEqualTo("10000000-0000-0000-0000-000000000000");
        assertThat(response.getTotalPrice()).isEqualTo(3000);
        assertThat(response.getTotalQuantity()).isEqualTo(3);
        assertThat(response.getStatus()).isEqualTo("DRAFT");
        verify(orderRepository).save(any(Order.class));
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void createOrder_emptyItems_throwsIllegalArgumentException() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId("10101010-1010-1010-1010-101010101010");
        request.setItems(List.of());

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order must contain at least one item");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_nullItems_throwsIllegalArgumentException() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId("10101010-1010-1010-1010-101010101010");
        request.setItems(null);

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order must contain at least one item");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_multipleItems_computesTotalsCorrectly() {
        Product product2 = new Product();
        product2.setId("22222222-2222-2222-2222-222222222222");
        product2.setName("Gadget");
        product2.setCode("GDG-002");
        product2.setPrice(500);
        product2.setTotalQuantity(100);

        Customer customer5 = new Customer();
        customer5.setId("55555555-5555-5555-5555-555555555555");
        customer5.setName("Customer 5");

        OrderItemRequest item1 = new OrderItemRequest();
        item1.setProductId("11111111-1111-1111-1111-111111111111");
        item1.setQuantity(2); // 2 * 1000 = 2000

        OrderItemRequest item2 = new OrderItemRequest();
        item2.setProductId("22222222-2222-2222-2222-222222222222");
        item2.setQuantity(4); // 4 * 500 = 2000

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId("55555555-5555-5555-5555-555555555555");
        request.setItems(List.of(item1, item2));

        Order savedOrder = new Order();
        savedOrder.setId("20000000-0000-0000-0000-000000000000");
        savedOrder.setCustomerId("55555555-5555-5555-5555-555555555555");
        savedOrder.setTotalPrice(4000);
        savedOrder.setTotalQuantity(6);
        savedOrder.setStatus(OrderStatus.DRAFT);

        when(productRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(product));
        when(productRepository.findById("22222222-2222-2222-2222-222222222222")).thenReturn(Optional.of(product2));
        when(customerRepository.findById("55555555-5555-5555-5555-555555555555")).thenReturn(Optional.of(customer5));
        when(customerRepository.existsById("55555555-5555-5555-5555-555555555555")).thenReturn(true);
        when(productRepository.existsById("11111111-1111-1111-1111-111111111111")).thenReturn(true);
        when(productRepository.existsById("22222222-2222-2222-2222-222222222222")).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> {
            Cart c = inv.getArgument(0);
            c.setId("11111111-1111-1111-1111-111111111111");
            return c;
        });

        OrderResponse response = orderService.createOrder(request);

        assertThat(response.getTotalPrice()).isEqualTo(4000);
        assertThat(response.getTotalQuantity()).isEqualTo(6);
        verify(cartRepository, times(2)).save(any(Cart.class));
    }
}
