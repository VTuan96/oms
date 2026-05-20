package com.oms.basket;

import com.oms.basket.dto.BasketItemResponse;
import com.oms.basket.dto.ConvertBasketRequest;
import com.oms.basket.dto.VoucherApplicationSummary;
import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.Cart;
import com.oms.order.CartRepository;
import com.oms.order.Order;
import com.oms.order.OrderPointStatus;
import com.oms.order.OrderRepository;
import com.oms.order.OrderService;
import com.oms.order.OrderStatus;
import com.oms.order.OrderStatusEvent;
import com.oms.order.OrderStatusEventRepository;
import com.oms.order.dto.OrderResponse;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductStockEvent;
import com.oms.product.ProductStockEventRepository;
import com.oms.product.ProductVariant;
import com.oms.product.ProductVariantRepository;
import com.oms.product.StockEventSource;
import com.oms.user.User;
import com.oms.user.UserRepository;
import com.oms.voucher.VoucherApplication;
import com.oms.voucher.VoucherApplicationRepository;
import com.oms.voucher.VoucherType;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BasketService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;
    private final VoucherApplicationRepository voucherApplicationRepository;
    private final ProductStockEventRepository productStockEventRepository;
    private final OrderStatusEventRepository orderStatusEventRepository;

    public BasketService(BasketRepository basketRepository,
                         ProductRepository productRepository,
                         ProductVariantRepository variantRepository,
                         UserRepository userRepository,
                         OrderService orderService,
                         OrderRepository orderRepository,
                         CartRepository cartRepository,
                         CustomerRepository customerRepository,
                         VoucherApplicationRepository voucherApplicationRepository,
                         ProductStockEventRepository productStockEventRepository,
                         OrderStatusEventRepository orderStatusEventRepository) {
        this.basketRepository = basketRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.userRepository = userRepository;
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.customerRepository = customerRepository;
        this.voucherApplicationRepository = voucherApplicationRepository;
        this.productStockEventRepository = productStockEventRepository;
        this.orderStatusEventRepository = orderStatusEventRepository;
    }

    public BasketItemResponse addItem(String userId, String productId, String variantId) {
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found: " + userId);
        }
        if (!productRepository.existsById(productId)) {
            throw new EntityNotFoundException("Product not found: " + productId);
        }
        if (variantId != null && !variantRepository.existsById(variantId)) {
            throw new EntityNotFoundException("Variant not found: " + variantId);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productId));

        ProductVariant variant = null;
        if (variantId != null) {
            variant = variantRepository.findById(variantId)
                    .orElseThrow(() -> new EntityNotFoundException("Variant not found: " + variantId));
        }

        Basket basket = new Basket();
        basket.setUserId(user.getId());
        basket.setProductId(product.getId());
        basket.setVariantId(variant != null ? variant.getId() : null);
        basket.setPrice(product.getPrice());

        Basket saved = basketRepository.save(basket);

        return toResponse(saved, product);
    }

    public List<BasketItemResponse> getItems(String userId) {
        return basketRepository.findByUserId(userId).stream()
                .map(basket -> {
                    Product product = productRepository.findById(basket.getProductId())
                            .orElseThrow(() -> new EntityNotFoundException("Product not found: " + basket.getProductId()));
                    return toResponse(basket, product);
                })
                .toList();
    }

    @Transactional
    public void removeItem(String userId, String basketId) {
        Basket basket = basketRepository.findById(basketId)
                .orElseThrow(() -> new EntityNotFoundException("Basket item not found: " + basketId));
        if (!basket.getUserId().equals(userId)) {
            throw new EntityNotFoundException("Basket item not found: " + basketId);
        }

        // If item has a FREE_PRODUCT voucher, also remove the free gift item
        if (basket.getVoucherApplicationId() != null) {
            voucherApplicationRepository.findById(basket.getVoucherApplicationId()).ifPresent(va -> {
                if (va.getVoucherType() == com.oms.voucher.VoucherType.FREE_PRODUCT) {
                    // Remove the free basket item using precise ID or fallback search
                    if (va.getFreeBasketItemId() != null) {
                        basketRepository.findById(va.getFreeBasketItemId())
                                .ifPresent(basketRepository::delete);
                    } else if (va.getFreeProductId() != null) {
                        basketRepository.findByUserId(userId).stream()
                                .filter(b -> b.getPrice() == 0
                                        && b.getVoucherApplicationId() == null
                                        && b.getProductId().equals(va.getFreeProductId()))
                                .findFirst()
                                .ifPresent(basketRepository::delete);
                    }
                }
                voucherApplicationRepository.delete(va);
            });
        }

        basketRepository.delete(basket);
    }

    @Transactional
    public OrderResponse convertToOrder(String userId, ConvertBasketRequest request) {
        List<Basket> items = basketRepository.findByUserId(userId);
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Basket is empty");
        }

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + request.getCustomerId()));

        int totalPrice = items.stream().mapToInt(Basket::getPrice).sum();
        int totalQuantity = items.stream().mapToInt(Basket::getQuantity).sum();

        Order order = new Order();
        order.setCustomerId(customer.getId());
        order.setNote(request.getNote());
        order.setCreatedAt(request.getDate() != null ? request.getDate() : LocalDateTime.now());
        order.setStatus(OrderStatus.DRAFT);
        order.setTotalPrice(totalPrice);
        order.setTotalQuantity(totalQuantity);
        order.setOrderPointStatus(OrderPointStatus.PENDING);
        order = orderRepository.save(order);

        // Record initial DRAFT status event
        orderStatusEventRepository.save(new OrderStatusEvent(order.getId(), null, OrderStatus.DRAFT, null));

        List<Cart> cartList = new ArrayList<>();
        for (Basket basket : items) {
            Cart cart = new Cart();
            cart.setOrderId(order.getId());
            cart.setCustomerId(customer.getId());
            cart.setProductId(basket.getProductId());
            cart.setVariantId(basket.getVariantId());
            cart.setPrice(basket.getPrice());
            cart.setQuantity(basket.getQuantity());
            cart.setCreatedAt(LocalDateTime.now());
            cart = cartRepository.save(cart);

            // Deduct stock on order creation (complimentary free-gift items are skipped â€” stock was already deducted at voucher application time)
            if (!isFreeGift(basket)) {
                if (basket.getVariantId() != null) {
                    orderService.decrementVariantQuantity(basket.getVariantId(), basket.getQuantity());
                    productStockEventRepository.save(new ProductStockEvent(
                            basket.getProductId(), basket.getVariantId(), -basket.getQuantity(),
                            StockEventSource.ORDER_DEDUCTION, order.getId()));
                } else {
                    // ACCESSORIES â€” deduct totalQuantity directly
                    Product product = productRepository.findById(basket.getProductId())
                            .orElseThrow(() -> new EntityNotFoundException("Product not found: " + basket.getProductId()));
                    if (product.getTotalQuantity() < basket.getQuantity()) {
                        throw new IllegalStateException("Insufficient stock for product: " + basket.getProductId());
                    }
                    product.setTotalQuantity(product.getTotalQuantity() - basket.getQuantity());
                    productRepository.save(product);
                    productStockEventRepository.save(new ProductStockEvent(
                            basket.getProductId(), null, -basket.getQuantity(),
                            StockEventSource.ORDER_DEDUCTION, order.getId()));
                }
            }

            VoucherApplication va = basket.getVoucherApplicationId() != null
                    ? voucherApplicationRepository.findById(basket.getVoucherApplicationId()).orElse(null)
                    : null;

            if (va != null) {
                basket.setVoucherApplicationId(null);
                basketRepository.save(basket);
                va.setBasketItemId(null);
                cart.setVoucherApplicationId(va.getId());
                cart = cartRepository.save(cart);
                va.setCartItemId(cart.getId());
                voucherApplicationRepository.save(va);
            }

            cartList.add(cart);
        }

        basketRepository.deleteByUserId(userId);
        return orderService.toResponse(order, cartList);
    }

    @Transactional
    public void clearBasket(String userId) {
        basketRepository.deleteByUserId(userId);
    }

    /**
     * Returns true if the basket item is a complimentary free gift (stock already deducted at voucher
     * application time), false if it is a paid item (including 100%-discounted DISCOUNT-voucher items).
     *
     * A basket item is a free gift when:
     *   - price == 0 AND voucherApplicationId == null (legacy free gift, no voucher record), OR
     *   - price == 0 AND voucherApplication.voucherType != DISCOUNT (i.e. FREE_PRODUCT)
     *
     * A basket item with price == 0 caused by a DISCOUNT voucher is NOT a free gift.
     */
    private boolean isFreeGift(Basket basket) {
        if (basket.getPrice() != 0) return false;
        if (basket.getVoucherApplicationId() == null) return true; // legacy free gift
        java.util.Optional<VoucherApplication> va = voucherApplicationRepository.findById(basket.getVoucherApplicationId());
        if (va.isEmpty()) return true; // defensive: treat as gift if record missing
        return va.get().getVoucherType() != VoucherType.DISCOUNT; // FREE_PRODUCT â†’ true; DISCOUNT â†’ false
    }

    public BasketItemResponse toResponse(Basket basket, Product product) {
        BasketItemResponse response = new BasketItemResponse();
        response.setId(basket.getId());

        if (product != null) {
            response.setProductId(product.getId());
            response.setProductName(product.getName());
            response.setProductCode(product.getCode());
            boolean freeGift = isFreeGift(basket);
            response.setPrice(freeGift ? product.getPrice() : basket.getPrice());
            // Set originalPrice only for complimentary gift items (FREE_PRODUCT or no voucher)
            if (freeGift) {
                response.setOriginalPrice(product.getPrice());
            }
        } else {
            response.setProductId(basket.getProductId());
            response.setPrice(basket.getPrice());
        }

        response.setQuantity(basket.getQuantity());

        ProductVariant variant = basket.getVariantId() != null
                ? variantRepository.findById(basket.getVariantId()).orElse(null)
                : null;

        response.setVariantId(basket.getVariantId());
        response.setPower(variant != null ? variant.getPower() : null);
        response.setVariantQuantity(variant != null ? variant.getQuantity() : null);

        VoucherApplication va = basket.getVoucherApplicationId() != null
                ? voucherApplicationRepository.findById(basket.getVoucherApplicationId()).orElse(null)
                : null;

        if (va != null) {
            VoucherApplicationSummary summary = new VoucherApplicationSummary();
            summary.setVoucherCode(va.getVoucherCode());
            summary.setVoucherType(va.getVoucherType());
            summary.setDiscountAmount(va.getDiscountAmount());
            summary.setFreeProductId(va.getFreeProductId());

            // Use the stored freeBasketItemId for precise identification (new records)
            // Fall back to productId search for older records without freeBasketItemId
            if (va.getFreeBasketItemId() != null) {
                summary.setFreeItemId(va.getFreeBasketItemId());
            } else if (va.getFreeProductId() != null) {
                basketRepository.findByUserId(basket.getUserId()).stream()
                        .filter(b -> b.getPrice() == 0
                                && b.getVoucherApplicationId() == null
                                && b.getProductId().equals(va.getFreeProductId()))
                        .findFirst()
                        .ifPresent(freeItem -> summary.setFreeItemId(freeItem.getId()));
            }

            response.setVoucherApplication(summary);
        }

        return response;
    }
}
