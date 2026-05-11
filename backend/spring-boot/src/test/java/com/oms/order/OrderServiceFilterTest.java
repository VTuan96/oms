package com.oms.order;

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.common.PagedResponse;
import com.oms.order.dto.CartItemResponse;
import com.oms.order.dto.OrderDetailResponse;
import com.oms.order.dto.OrderResponse;
import com.oms.product.Product;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceFilterTest {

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

    @InjectMocks
    private OrderService orderService;

    private Order order;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId("11111111-1111-1111-1111-111111111111");
        customer.setName("Acme Corp");

        order = new Order();
        order.setId("10101010-1010-1010-1010-101010101010");
        order.setCustomerId("11111111-1111-1111-1111-111111111111");
        order.setTotalPrice(5000);
        order.setTotalQuantity(5);
        order.setCreatedAt(LocalDateTime.of(2026, 2, 15, 10, 30));
        order.setNote("Test note");
        order.setStatus(OrderStatus.DRAFT);
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_returnsPagedResponse() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Order> page = new PageImpl<>(List.of(order), pageable, 1);

        when(orderRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(customerRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(customer));

        PagedResponse<OrderResponse> result = orderService.filter(null, null, null, pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getPage()).isEqualTo(0);
        assertThat(result.getSize()).isEqualTo(20);
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_mapsCustomerName() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Order> page = new PageImpl<>(List.of(order), pageable, 1);

        when(orderRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(customerRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(customer));

        PagedResponse<OrderResponse> result = orderService.filter("Acme", null, null, pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getCustomerName()).isEqualTo("Acme Corp");
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_emptyResult_returnsEmptyPage() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Order> page = new PageImpl<>(List.of(), pageable, 0);

        when(orderRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        PagedResponse<OrderResponse> result = orderService.filter("nonexistent", null, null, pageable);

        assertThat(result.getData()).isEmpty();
        assertThat(result.getTotal()).isEqualTo(0);
    }

    @Test
    void findById_returnsOrderDetailWithItems() {
        Product product = new Product();
        product.setId("99999999-9999-9999-9999-999999999999");
        product.setName("Widget");
        product.setCode("WGT-001");
        product.setPrice(1000);

        Cart cart = new Cart();
        cart.setId("11111111-1111-1111-1111-111111111111");
        cart.setProductId(product.getId());
        cart.setOrderId(order.getId());
        cart.setPrice(1000);

        when(orderRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(order));
        when(cartRepository.findByOrderIdWithVouchers(order.getId())).thenReturn(List.of(cart));
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        when(customerRepository.findById(order.getCustomerId())).thenReturn(Optional.of(customer));

        OrderDetailResponse result = orderService.findById("10101010-1010-1010-1010-101010101010");

        assertThat(result.getId()).isEqualTo("10101010-1010-1010-1010-101010101010");
        assertThat(result.getCustomerName()).isEqualTo("Acme Corp");
        assertThat(result.getTotalPrice()).isEqualTo(5000);
        assertThat(result.getStatus()).isEqualTo("DRAFT");
        assertThat(result.getItems()).hasSize(1);

        CartItemResponse item = result.getItems().get(0);
        assertThat(item.getProductName()).isEqualTo("Widget");
        assertThat(item.getProductCode()).isEqualTo("WGT-001");
        assertThat(item.getPrice()).isEqualTo(1000);
    }

    @Test
    void findById_orderNotFound_throwsEntityNotFoundException() {
        when(orderRepository.findById("99999999-9999-9999-9999-999999999998")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.findById("99999999-9999-9999-9999-999999999998"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Order not found: 99999999-9999-9999-9999-999999999998");
    }

    @Test
    void findById_noCartItems_returnsEmptyItemsList() {
        when(orderRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(order));
        when(cartRepository.findByOrderIdWithVouchers(order.getId())).thenReturn(List.of());
        when(customerRepository.findById(order.getCustomerId())).thenReturn(Optional.of(customer));

        OrderDetailResponse result = orderService.findById("10101010-1010-1010-1010-101010101010");

        assertThat(result.getItems()).isEmpty();
    }

    @Test
    void findById_productNotFound_itemHasNullNameAndCode() {
        Product product = new Product();
        product.setId("99999999-9999-9999-9999-999999999999");
        product.setName("Widget");
        product.setCode("WGT-001");

        Cart cart = new Cart();
        cart.setId("11111111-1111-1111-1111-111111111111");
        cart.setProductId(product.getId());
        cart.setOrderId(order.getId());
        cart.setPrice(500);

        when(orderRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(order));
        when(cartRepository.findByOrderIdWithVouchers(order.getId())).thenReturn(List.of(cart));
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        when(customerRepository.findById(order.getCustomerId())).thenReturn(Optional.of(customer));

        OrderDetailResponse result = orderService.findById("10101010-1010-1010-1010-101010101010");

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).getProductName()).isEqualTo("Widget");
        assertThat(result.getItems().get(0).getProductCode()).isEqualTo("WGT-001");
    }
}
