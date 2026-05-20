package com.oms.order;

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.dto.OrderResponse;
import com.oms.product.ProductRepository;
import com.oms.product.ProductService;
import com.oms.product.ProductVariantRepository;
import com.oms.voucher.VoucherApplicationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderStatusTest {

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
    private com.oms.product.ProductStockEventRepository productStockEventRepository;

    @Mock
    private com.oms.loyalty.LoyaltyService loyaltyService;

    @InjectMocks
    private OrderService orderService;

    private Order order;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer();
        customer.setId("10101010-1010-1010-1010-101010101010");

        order = new Order();
        order.setId("11111111-1111-1111-1111-111111111111");
        order.setCustomerId("10101010-1010-1010-1010-101010101010");
        order.setTotalPrice(1000);
        order.setTotalQuantity(2);
    }

    @Test
    void updateStatus_draftToConfirmed_valid() {
        order.setStatus(OrderStatus.DRAFT);
        order.setOrderPointStatus(OrderPointStatus.PENDING);
        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.updateStatus("11111111-1111-1111-1111-111111111111", OrderStatus.CONFIRMED, null);

        assertThat(response.getStatus()).isEqualTo("CONFIRMED");
    }

    @Test
    void updateStatus_draftToCancelled_valid() {
        order.setStatus(OrderStatus.DRAFT);
        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cartRepository.findByOrderId(any())).thenReturn(java.util.List.of());

        OrderResponse response = orderService.updateStatus("11111111-1111-1111-1111-111111111111", OrderStatus.CANCELLED, null);

        assertThat(response.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    void updateStatus_confirmedToReturned_valid() {
        order.setStatus(OrderStatus.CONFIRMED);
        order.setOrderPointStatus(OrderPointStatus.EARNED);
        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cartRepository.findByOrderId(any())).thenReturn(java.util.List.of());

        OrderResponse response = orderService.updateStatus("11111111-1111-1111-1111-111111111111", OrderStatus.RETURNED, null);

        assertThat(response.getStatus()).isEqualTo("RETURNED");
    }

    @Test
    void updateStatus_confirmedToCancelled_throwsIllegalArgumentException() {
        order.setStatus(OrderStatus.CONFIRMED);
        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateStatus("11111111-1111-1111-1111-111111111111", OrderStatus.CANCELLED, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid status transition");
    }

    @Test
    void updateStatus_draftToReturned_throwsIllegalArgumentException() {
        order.setStatus(OrderStatus.DRAFT);
        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateStatus("11111111-1111-1111-1111-111111111111", OrderStatus.RETURNED, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid status transition");
    }

    @Test
    void updateStatus_orderNotFound_throwsEntityNotFoundException() {
        when(orderRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateStatus("99999999-9999-9999-9999-999999999999", OrderStatus.CONFIRMED, null))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Order not found: 99999999-9999-9999-9999-999999999999");
    }
}
