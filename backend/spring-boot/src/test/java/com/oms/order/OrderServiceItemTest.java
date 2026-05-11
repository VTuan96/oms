package com.oms.order;

import com.oms.order.dto.CartItemResponse;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductService;
import com.oms.product.ProductVariantRepository;
import com.oms.customer.CustomerRepository;
import com.oms.voucher.VoucherApplicationRepository;
import jakarta.persistence.EntityNotFoundException;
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
class OrderServiceItemTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartRepository cartRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private ProductRepository productRepository;
    @Mock private ProductVariantRepository variantRepository;
    @Mock private ProductService productService;
    @Mock private com.oms.voucher.VoucherService voucherService;
    @Mock private VoucherApplicationRepository voucherApplicationRepository;
    @Mock private OrderStatusEventRepository orderStatusEventRepository;

    @InjectMocks
    private OrderService orderService;

    private Order draftOrder;
    private Order confirmedOrder;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId("11111111-1111-1111-1111-111111111111");
        product.setName("Widget");
        product.setCode("WGT-001");
        product.setPrice(1000);

        // cart with price = 3000 (3 units at 1000 each)
        cart = new Cart();
        cart.setId("10101010-1010-1010-1010-101010101010");
        cart.setProductId(product.getId());
        cart.setPrice(3000);
        cart.setQuantity(3);

        draftOrder = new Order();
        draftOrder.setId("11111111-1111-1111-1111-111111111111");
        draftOrder.setStatus(OrderStatus.DRAFT);
        draftOrder.setTotalPrice(3000);
        draftOrder.setTotalQuantity(3);

        confirmedOrder = new Order();
        confirmedOrder.setId("22222222-2222-2222-2222-222222222222");
        confirmedOrder.setStatus(OrderStatus.CONFIRMED);
    }

    // ---- updateItem tests ----

    @Test
    void updateItem_validRequest_updatesPrice() {
        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(draftOrder));
        when(cartRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(cart));
        when(productRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(product));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cartRepository.findByOrderId(draftOrder.getId())).thenReturn(List.of(cart));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        List<CartItemResponse> result = orderService.updateItem(
                "11111111-1111-1111-1111-111111111111",
                "10101010-1010-1010-1010-101010101010",
                5);

        assertThat(cart.getPrice()).isEqualTo(5000); // 5 * 1000
        verify(cartRepository).save(cart);
        verify(orderRepository).save(draftOrder);
        assertThat(result).hasSize(1);
    }

    @Test
    void updateItem_orderNotDraft_throwsIllegalStateException() {
        when(orderRepository.findById("22222222-2222-2222-2222-222222222222")).thenReturn(Optional.of(confirmedOrder));

        assertThatThrownBy(() -> orderService.updateItem(
                "22222222-2222-2222-2222-222222222222",
                "10101010-1010-1010-1010-101010101010",
                5))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot modify a finalized order");

        verify(cartRepository, never()).save(any());
    }

    @Test
    void updateItem_orderNotFound_throwsEntityNotFoundException() {
        when(orderRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateItem(
                "99999999-9999-9999-9999-999999999999",
                "10101010-1010-1010-1010-101010101010",
                5))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateItem_cartItemNotFound_throwsEntityNotFoundException() {
        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(draftOrder));
        when(cartRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateItem(
                "11111111-1111-1111-1111-111111111111",
                "99999999-9999-9999-9999-999999999999",
                5))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateItem_recalculatesOrderTotals() {
        Cart cart2 = new Cart();
        cart2.setId("11111111-1111-1111-1111-111111111112");
        cart2.setProductId(product.getId());
        cart2.setPrice(2000);

        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(draftOrder));
        when(cartRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(cart));
        when(productRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(product));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cartRepository.findByOrderId(draftOrder.getId())).thenReturn(List.of(cart, cart2));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        orderService.updateItem(
                "11111111-1111-1111-1111-111111111111",
                "10101010-1010-1010-1010-101010101010",
                5);

        assertThat(draftOrder.getTotalPrice()).isEqualTo(7000);
    }

    // ---- deleteItem tests ----

    @Test
    void deleteItem_validRequest_deletesCart() {
        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(draftOrder));
        when(cartRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(cart));
        when(cartRepository.findByOrderId(draftOrder.getId())).thenReturn(List.of());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        orderService.deleteItem(
                "11111111-1111-1111-1111-111111111111",
                "10101010-1010-1010-1010-101010101010");

        verify(cartRepository).deleteById("10101010-1010-1010-1010-101010101010");
        verify(orderRepository).save(draftOrder);
    }

    @Test
    void deleteItem_orderNotDraft_throwsIllegalStateException() {
        when(orderRepository.findById("22222222-2222-2222-2222-222222222222")).thenReturn(Optional.of(confirmedOrder));

        assertThatThrownBy(() -> orderService.deleteItem(
                "22222222-2222-2222-2222-222222222222",
                "10101010-1010-1010-1010-101010101010"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot modify a finalized order");

        verify(cartRepository, never()).deleteById(any());
    }

    @Test
    void deleteItem_orderNotFound_throwsEntityNotFoundException() {
        when(orderRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteItem(
                "99999999-9999-9999-9999-999999999999",
                "10101010-1010-1010-1010-101010101010"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void deleteItem_cartItemNotFound_throwsEntityNotFoundException() {
        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(draftOrder));
        when(cartRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteItem(
                "11111111-1111-1111-1111-111111111111",
                "99999999-9999-9999-9999-999999999999"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void deleteItem_recalculatesOrderTotalsAfterDeletion() {
        Cart remaining = new Cart();
        remaining.setId("11111111-1111-1111-1111-111111111112");
        remaining.setProductId(product.getId());
        remaining.setPrice(2000);

        when(orderRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(draftOrder));
        when(cartRepository.findById("10101010-1010-1010-1010-101010101010")).thenReturn(Optional.of(cart));
        when(cartRepository.findByOrderId(draftOrder.getId())).thenReturn(List.of(remaining));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        orderService.deleteItem(
                "11111111-1111-1111-1111-111111111111",
                "10101010-1010-1010-1010-101010101010");

        assertThat(draftOrder.getTotalPrice()).isEqualTo(2000);
    }
}
