package com.oms.order;

import com.oms.common.PagedResponse;
import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.loyalty.LoyaltyService;
import com.oms.order.dto.CartItemResponse;
import com.oms.order.dto.CreateOrderRequest;
import com.oms.order.dto.OrderDetailResponse;
import com.oms.order.dto.OrderItemRequest;
import com.oms.order.dto.OrderResponse;
import com.oms.order.dto.OrderStatusEventResponse;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductService;
import com.oms.product.ProductStockEvent;
import com.oms.product.ProductStockEventRepository;
import com.oms.product.ProductVariant;
import com.oms.product.ProductVariantRepository;
import com.oms.product.StockEventSource;
import com.oms.voucher.VoucherApplication;
import com.oms.voucher.VoucherApplicationRepository;
import com.oms.voucher.VoucherService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductService productService;
    private final VoucherService voucherService;
    private final VoucherApplicationRepository voucherApplicationRepository;
    private final OrderStatusEventRepository orderStatusEventRepository;
    private final ProductStockEventRepository productStockEventRepository;
    private final LoyaltyService loyaltyService;

    public OrderService(OrderRepository orderRepository,
                        CartRepository cartRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository,
                        ProductVariantRepository variantRepository,
                        ProductService productService,
                        @Lazy VoucherService voucherService,
                        VoucherApplicationRepository voucherApplicationRepository,
                        OrderStatusEventRepository orderStatusEventRepository,
                        ProductStockEventRepository productStockEventRepository,
                        LoyaltyService loyaltyService) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.productService = productService;
        this.voucherService = voucherService;
        this.voucherApplicationRepository = voucherApplicationRepository;
        this.orderStatusEventRepository = orderStatusEventRepository;
        this.productStockEventRepository = productStockEventRepository;
        this.loyaltyService = loyaltyService;
    }

    @Retryable(retryFor = CannotAcquireLockException.class, maxAttempts = 3, backoff = @Backoff(delay = 50))
    @Transactional
    public void decrementVariantQuantity(String variantId, int requestedQty) {
        ProductVariant variant = variantRepository.findByIdForUpdate(variantId)
            .orElseThrow(() -> new EntityNotFoundException("Variant not found: " + variantId));
        if (variant.getQuantity() < requestedQty)
            throw new IllegalStateException("Insufficient stock for variant: " + variantId);
        variant.setQuantity(variant.getQuantity() - requestedQty);
        variantRepository.save(variant);
        Product product = productRepository.findById(variant.getProductId())
            .orElseThrow(() -> new EntityNotFoundException("Product not found: " + variant.getProductId()));
        productService.syncTotalQuantity(product);
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        // Referential integrity check
        if (!customerRepository.existsById(request.getCustomerId())) {
            throw new EntityNotFoundException("Customer not found: " + request.getCustomerId());
        }

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + request.getCustomerId()));

        int totalPrice = 0;
        int totalQuantity = 0;

        for (OrderItemRequest item : request.getItems()) {
            if (!productRepository.existsById(item.getProductId())) {
                throw new EntityNotFoundException("Product not found: " + item.getProductId());
            }
            if (item.getVariantId() != null && !variantRepository.existsById(item.getVariantId())) {
                throw new EntityNotFoundException("Variant not found: " + item.getVariantId());
            }
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Product not found: " + item.getProductId()));
            totalPrice += product.getPrice() * item.getQuantity();
            totalQuantity += item.getQuantity();
        }

        Order order = new Order();
        order.setCustomerId(customer.getId());
        order.setNote(request.getNote());
        order.setCreatedAt(request.getDate() != null ? request.getDate() : LocalDateTime.now());
        order.setStatus(OrderStatus.DRAFT);
        order.setTotalPrice(totalPrice);
        order.setTotalQuantity(totalQuantity);
        order.setOrderPointStatus(OrderPointStatus.PENDING);
        order = orderRepository.save(order);

        // Task 5.1 — record initial DRAFT status event
        orderStatusEventRepository.save(new OrderStatusEvent(order.getId(), null, OrderStatus.DRAFT, null));

        List<Cart> cartList = new ArrayList<>();
        for (OrderItemRequest item : request.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Product not found: " + item.getProductId()));

            Cart cart = new Cart();
            cart.setOrderId(order.getId());
            cart.setCustomerId(customer.getId());
            cart.setProductId(product.getId());
            cart.setPrice(product.getPrice() * item.getQuantity());
            cart.setQuantity(item.getQuantity());
            cart.setCreatedAt(LocalDateTime.now());

            if (item.getVariantId() != null) {
                decrementVariantQuantity(item.getVariantId(), item.getQuantity());
                ProductVariant variant = variantRepository.findById(item.getVariantId())
                        .orElseThrow(() -> new EntityNotFoundException("Variant not found: " + item.getVariantId()));
                cart.setVariantId(variant.getId());
            } else {
                // ACCESSORIES — deduct totalQuantity directly on creation
                Product product2 = productRepository.findById(item.getProductId())
                        .orElseThrow(() -> new EntityNotFoundException("Product not found: " + item.getProductId()));
                if (product2.getTotalQuantity() < item.getQuantity()) {
                    throw new IllegalStateException("Insufficient stock for product: " + item.getProductId());
                }
                product2.setTotalQuantity(product2.getTotalQuantity() - item.getQuantity());
                productRepository.save(product2);
            }

            cartList.add(cartRepository.save(cart));

            // Task 8.1 — record stock deduction event per cart item
            if (item.getVariantId() != null) {
                productStockEventRepository.save(new ProductStockEvent(
                        product.getId(), item.getVariantId(), -item.getQuantity(),
                        StockEventSource.ORDER_DEDUCTION, order.getId()));
            } else {
                productStockEventRepository.save(new ProductStockEvent(
                        product.getId(), null, -item.getQuantity(),
                        StockEventSource.ORDER_DEDUCTION, order.getId()));
            }        }

        return toResponse(order, cartList);
    }

    public PagedResponse<OrderResponse> filter(String customerName, LocalDate from, LocalDate to, Pageable pageable) {
        return filter(customerName, from, to, null, pageable);
    }

    public PagedResponse<OrderResponse> filter(String customerName, LocalDate from, LocalDate to, String orderId, Pageable pageable) {
        Page<Order> page = orderRepository.findAll(
                OrderSpecification.withFilters(customerName, from, to, orderId), pageable);
        List<OrderResponse> data = page.getContent().stream()
                .map(order -> toResponse(order, null))
                .toList();
        return PagedResponse.of(data, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    public List<CartItemResponse> getItems(String orderId) {
        orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        List<Cart> carts = cartRepository.findByOrderIdWithVouchers(orderId);
        return carts.stream().map(this::toCartItemResponse).toList();
    }

    @Transactional
    public List<CartItemResponse> updateItem(String orderId, String itemId, int newQuantity) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new IllegalStateException("Cannot modify a finalized order");
        }

        Cart cart = cartRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Cart item not found: " + itemId));

        Product product = productRepository.findById(cart.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + cart.getProductId()));

        cart.setPrice(product.getPrice() * newQuantity);

        cartRepository.save(cart);

        List<Cart> allItems = cartRepository.findByOrderId(orderId);
        int totalPrice = allItems.stream().mapToInt(Cart::getPrice).sum();
        int totalQuantity = allItems.stream().mapToInt(Cart::getQuantity).sum();
        order.setTotalPrice(totalPrice);
        order.setTotalQuantity(totalQuantity);
        orderRepository.save(order);

        return allItems.stream().map(this::toCartItemResponse).toList();
    }

    @Transactional
    public void deleteItem(String orderId, String itemId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new IllegalStateException("Cannot modify a finalized order");
        }

        Cart cart = cartRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Cart item not found: " + itemId));

        cartRepository.deleteById(itemId);

        List<Cart> remaining = cartRepository.findByOrderId(orderId);
        int totalPrice = remaining.stream().mapToInt(Cart::getPrice).sum();
        int totalQuantity = remaining.stream().mapToInt(Cart::getQuantity).sum();
        order.setTotalPrice(totalPrice);
        order.setTotalQuantity(totalQuantity);
        orderRepository.save(order);
    }

    @Transactional
    public OrderResponse updateStatus(String orderId, OrderStatus newStatus, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));

        OrderStatus current = order.getStatus();
        boolean valid = (current == OrderStatus.DRAFT && newStatus == OrderStatus.CONFIRMED)
                || (current == OrderStatus.DRAFT && newStatus == OrderStatus.CANCELLED)
                || (current == OrderStatus.CONFIRMED && newStatus == OrderStatus.RETURNED);

        if (!valid) {
            throw new IllegalArgumentException("Invalid status transition");
        }

        OrderStatus fromStatus = order.getStatus(); // Task 5.2 — capture before update
        order.setStatus(newStatus);
        if (reason != null && !reason.isBlank()) {
            order.setCancelReason(reason);
        }
        order = orderRepository.save(order);

        // Task 5.2 — record status transition event
        orderStatusEventRepository.save(new OrderStatusEvent(order.getId(), fromStatus, newStatus, reason));

        if (newStatus == OrderStatus.CONFIRMED) {
            loyaltyService.earnPoints(order);
        } else if (newStatus == OrderStatus.CANCELLED) {
            restoreStockOnCancellation(order);
            voucherService.reverseApplicationsForOrder(order);
        } else if (newStatus == OrderStatus.RETURNED) {
            restoreStockOnCancellation(order);
            voucherService.reverseApplicationsForOrder(order);
            loyaltyService.reversePoints(order);
        }

        return toResponse(order, null);
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse findById(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + id));

        List<Cart> carts = cartRepository.findByOrderIdWithVouchers(order.getId());
        List<CartItemResponse> items = carts.stream()
                .map(this::toCartItemResponse)
                .toList();

        return toDetailResponse(order, items);
    }

    // Task 5.4 — get paginated status history for an order
    @Transactional(readOnly = true)
    public PagedResponse<OrderStatusEventResponse> getStatusHistory(String orderId, Pageable pageable) {
        if (!orderRepository.existsById(orderId)) {
            throw new EntityNotFoundException("Order not found: " + orderId);
        }
        Page<OrderStatusEvent> page = orderStatusEventRepository.findByOrderIdOrderByOccurredAtDesc(orderId, pageable);
        List<OrderStatusEventResponse> data = page.getContent().stream()
                .map(this::toStatusEventResponse)
                .toList();
        return PagedResponse.of(data, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private OrderStatusEventResponse toStatusEventResponse(OrderStatusEvent event) {
        OrderStatusEventResponse response = new OrderStatusEventResponse();
        response.setId(event.getId());
        response.setOrderId(event.getOrderId());
        response.setFromStatus(event.getFromStatus() != null ? event.getFromStatus().name() : null);
        response.setToStatus(event.getToStatus() != null ? event.getToStatus().name() : null);
        response.setReason(event.getReason());
        response.setOccurredAt(event.getOccurredAt() != null ? event.getOccurredAt().toString() : null);
        return response;
    }

    @Retryable(retryFor = CannotAcquireLockException.class, maxAttempts = 3, backoff = @Backoff(delay = 50))
    @Transactional
    private void restoreStockOnCancellation(Order order) {
        List<Cart> carts = cartRepository.findByOrderId(order.getId());
        Set<String> affectedProductIds = new HashSet<>();
        for (Cart cart : carts) {
            // Skip complimentary gift items (price=0) — their stock is restored by reverseApplicationsForOrder
            if (cart.getPrice() == 0) continue;

            if (cart.getVariantId() != null) {
                ProductVariant variant = variantRepository.findByIdForUpdate(cart.getVariantId())
                    .orElseThrow(() -> new EntityNotFoundException("Variant not found: " + cart.getVariantId()));
                variant.setQuantity(variant.getQuantity() + cart.getQuantity());
                variantRepository.save(variant);
                affectedProductIds.add(variant.getProductId());
                // Task 8.2 — record stock restoration event for variant item
                productStockEventRepository.save(new ProductStockEvent(
                        variant.getProductId(), variant.getId(), +cart.getQuantity(),
                        StockEventSource.ORDER_CANCELLATION, order.getId()));
            } else {
                // ACCESSORIES — restore product totalQuantity directly
                Product product = productRepository.findById(cart.getProductId()).orElse(null);
                if (product != null) {
                    product.setTotalQuantity(product.getTotalQuantity() + cart.getQuantity());
                    productRepository.save(product);
                    // Task 8.2 — record stock restoration event for accessory item
                    productStockEventRepository.save(new ProductStockEvent(
                            cart.getProductId(), null, +cart.getQuantity(),
                            StockEventSource.ORDER_CANCELLATION, order.getId()));
                }
            }
        }
        for (String productId : affectedProductIds) {
            Product product = productRepository.findById(productId).orElse(null);
            if (product != null) {
                productService.syncTotalQuantity(product);
            }
        }
    }

    private CartItemResponse toCartItemResponse(Cart cart) {
        CartItemResponse item = new CartItemResponse();
        item.setId(cart.getId());
        item.setProductId(cart.getProductId());
        item.setPrice(cart.getPrice());

        Product product = productRepository.findById(cart.getProductId()).orElse(null);
        if (product != null) {
            item.setProductName(product.getName());
            item.setProductCode(product.getCode());
            if (product.getPrice() > 0) {
                item.setQuantity(cart.getQuantity());
            }
        }

        if (cart.getVariantId() != null) {
            ProductVariant variant = variantRepository.findById(cart.getVariantId()).orElse(null);
            item.setVariantId(cart.getVariantId());
            item.setPower(variant != null ? variant.getPower() : null);
        }

        if (cart.getVoucherApplicationId() != null) {
            VoucherApplication va = voucherApplicationRepository.findById(cart.getVoucherApplicationId()).orElse(null);
            if (va != null) {
                com.oms.basket.dto.VoucherApplicationSummary summary = new com.oms.basket.dto.VoucherApplicationSummary();
                summary.setVoucherCode(va.getVoucherCode());
                summary.setVoucherType(va.getVoucherType());
                summary.setDiscountAmount(va.getDiscountAmount());
                summary.setFreeProductId(va.getFreeProductId());
                item.setVoucherApplication(summary);
                if (va.getDiscountAmount() != null) {
                    item.setOriginalPrice(cart.getPrice() + va.getDiscountAmount());
                }
            }
        }

        return item;
    }

    public OrderResponse toResponse(Order order, List<Cart> carts) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setCustomerId(order.getCustomerId());

        Customer customer = customerRepository.findById(order.getCustomerId()).orElse(null);
        if (customer != null) {
            response.setCustomerName(customer.getName());
        }

        response.setTotalPrice(order.getTotalPrice());
        response.setTotalQuantity(order.getTotalQuantity());
        response.setDate(order.getCreatedAt() != null ? order.getCreatedAt().toString() : null);
        response.setNote(order.getNote());
        response.setCancelReason(order.getCancelReason());
        response.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
        if (carts != null && !carts.isEmpty()) {
            response.setItems(carts.stream().map(this::toCartItemResponse).toList());
        }
        return response;
    }

    private OrderDetailResponse toDetailResponse(Order order, List<CartItemResponse> items) {
        OrderDetailResponse response = new OrderDetailResponse();
        response.setId(order.getId());
        response.setCustomerId(order.getCustomerId());

        Customer customer = customerRepository.findById(order.getCustomerId()).orElse(null);
        if (customer != null) {
            response.setCustomerName(customer.getName());
        }

        response.setTotalPrice(order.getTotalPrice());
        response.setTotalQuantity(order.getTotalQuantity());
        response.setDate(order.getCreatedAt() != null ? order.getCreatedAt().toString() : null);
        response.setNote(order.getNote());
        response.setCancelReason(order.getCancelReason());
        response.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
        response.setItems(items);
        return response;
    }
}
