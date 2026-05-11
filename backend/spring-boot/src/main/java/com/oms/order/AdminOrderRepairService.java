package com.oms.order;

import com.oms.customer.CustomerRepository;
import com.oms.order.dto.BrokenCartItemInfo;
import com.oms.order.dto.BrokenOrderResponse;
import com.oms.order.dto.RepairResultResponse;
import com.oms.product.*;
import com.oms.voucher.VoucherApplication;
import com.oms.voucher.VoucherApplicationRepository;
import com.oms.voucher.VoucherType;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class AdminOrderRepairService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final VoucherApplicationRepository voucherApplicationRepository;
    private final ProductStockEventRepository productStockEventRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CustomerRepository customerRepository;
    private final ProductService productService;

    public AdminOrderRepairService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            VoucherApplicationRepository voucherApplicationRepository,
            ProductStockEventRepository productStockEventRepository,
            ProductRepository productRepository,
            ProductVariantRepository productVariantRepository,
            CustomerRepository customerRepository,
            ProductService productService) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.voucherApplicationRepository = voucherApplicationRepository;
        this.productStockEventRepository = productStockEventRepository;
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.customerRepository = customerRepository;
        this.productService = productService;
    }

    /**
     * Scans all orders for broken stock records.
     * A broken order has at least one cart item where:
     *   - price == 0
     *   - voucherApplicationId is not null
     *   - voucherType == DISCOUNT
     *   - no ProductStockEvent with source=ORDER_DEDUCTION exists for that order+product+variant
     *     OR (for CONTACT_LENS) product.total_quantity != sum of all variant quantities
     */
    @Transactional(readOnly = true)
    public List<BrokenOrderResponse> scanBrokenOrders() {
        List<Order> allOrders = orderRepository.findAll();
        List<BrokenOrderResponse> result = new ArrayList<>();

        for (Order order : allOrders) {
            List<Cart> carts = cartRepository.findByOrderId(order.getId());
            List<BrokenCartItemInfo> brokenItems = new ArrayList<>();

            for (Cart cart : carts) {
                if (cart.getPrice() != 0) continue;
                if (cart.getVoucherApplicationId() == null) continue;

                Optional<VoucherApplication> vaOpt = voucherApplicationRepository.findById(cart.getVoucherApplicationId());
                if (vaOpt.isEmpty()) continue;
                VoucherApplication va = vaOpt.get();
                if (va.getVoucherType() != VoucherType.DISCOUNT) continue;

                // Check if stock event already exists (idempotency)
                boolean eventExists = productStockEventRepository
                        .existsBySourceReferenceIdAndSourceAndProductIdAndVariantId(
                                order.getId(), StockEventSource.ORDER_DEDUCTION,
                                cart.getProductId(), cart.getVariantId());

                // For CONTACT_LENS (has variantId): also check if total_quantity is out of sync
                boolean totalQuantityMismatch = false;
                if (cart.getVariantId() != null) {
                    totalQuantityMismatch = isProductTotalQuantityMismatched(cart.getProductId());
                }

                if (eventExists && !totalQuantityMismatch) continue;

                // This cart item is broken — build reason
                String reason;
                if (!eventExists && totalQuantityMismatch) {
                    reason = "Voucher \"" + va.getVoucherCode() + "\" reduced price to 0 but stock deduction was skipped; product total_quantity is also out of sync with variant quantities";
                } else if (!eventExists) {
                    reason = "Voucher \"" + va.getVoucherCode() + "\" reduced price to 0 but stock deduction was skipped";
                } else {
                    reason = "Voucher \"" + va.getVoucherCode() + "\" stock event exists but product total_quantity is out of sync with variant quantities";
                }

                BrokenCartItemInfo info = new BrokenCartItemInfo();
                info.setCartItemId(cart.getId());
                info.setProductId(cart.getProductId());
                info.setVariantId(cart.getVariantId());
                info.setQuantity(cart.getQuantity());
                info.setVoucherCode(va.getVoucherCode());
                info.setReason(reason);

                // Fetch product name
                productRepository.findById(cart.getProductId()).ifPresent(p -> info.setProductName(p.getName()));

                brokenItems.add(info);
            }

            if (!brokenItems.isEmpty()) {
                BrokenOrderResponse orderResponse = new BrokenOrderResponse();
                orderResponse.setOrderId(order.getId());
                orderResponse.setCustomerId(order.getCustomerId());
                orderResponse.setOrderDate(order.getCreatedAt() != null ? order.getCreatedAt().toString() : null);
                orderResponse.setBrokenItems(brokenItems);

                // Fetch customer name
                customerRepository.findById(order.getCustomerId())
                        .ifPresent(c -> orderResponse.setCustomerName(c.getName()));

                result.add(orderResponse);
            }
        }

        return result;
    }

    /**
     * Returns true if the product's total_quantity does not equal the sum of its variant quantities.
     * Only meaningful for CONTACT_LENS products (which have variants).
     */
    private boolean isProductTotalQuantityMismatched(String productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return false;
        List<ProductVariant> variants = productVariantRepository.findByProductId(productId);
        int variantSum = variants.stream().mapToInt(ProductVariant::getQuantity).sum();
        return product.getTotalQuantity() != variantSum;
    }

    /**
     * Repairs broken orders by creating missing ProductStockEvent records,
     * decrementing stock quantities, and syncing product total_quantity.
     * Idempotent — skips items that already have a matching ORDER_DEDUCTION event,
     * but still syncs total_quantity if it is out of sync.
     */
    @Transactional
    public RepairResultResponse repairOrders(List<String> orderIds) {
        int repairedCount = 0;
        int skippedCount = 0;
        List<String> repairedItems = new ArrayList<>();
        List<String> skippedItems = new ArrayList<>();

        // Track products whose total_quantity needs syncing after all variant deductions
        Set<String> productsToSync = new HashSet<>();

        for (String orderId : orderIds) {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));

            List<Cart> carts = cartRepository.findByOrderId(orderId);

            for (Cart cart : carts) {
                if (cart.getPrice() != 0) continue;
                if (cart.getVoucherApplicationId() == null) continue;

                Optional<VoucherApplication> vaOpt = voucherApplicationRepository.findById(cart.getVoucherApplicationId());
                if (vaOpt.isEmpty()) continue;
                VoucherApplication va = vaOpt.get();
                if (va.getVoucherType() != VoucherType.DISCOUNT) continue;

                // Idempotency check for stock event
                boolean eventExists = productStockEventRepository
                        .existsBySourceReferenceIdAndSourceAndProductIdAndVariantId(
                                orderId, StockEventSource.ORDER_DEDUCTION,
                                cart.getProductId(), cart.getVariantId());

                if (eventExists) {
                    // Stock event already exists — but total_quantity may still be out of sync
                    if (cart.getVariantId() != null) {
                        productsToSync.add(cart.getProductId());
                    }
                    skippedCount++;
                    skippedItems.add(cart.getId());
                    continue;
                }

                // Deduct stock
                if (cart.getVariantId() != null) {
                    // CONTACT_LENS — decrement variant quantity; total_quantity synced below
                    final int qty = cart.getQuantity();
                    productVariantRepository.findById(cart.getVariantId()).ifPresent(variant -> {
                        variant.setQuantity(variant.getQuantity() - qty);
                        productVariantRepository.save(variant);
                    });
                    productsToSync.add(cart.getProductId());
                } else {
                    // ACCESSORIES — decrement product total_quantity directly
                    final int qty = cart.getQuantity();
                    productRepository.findById(cart.getProductId()).ifPresent(product -> {
                        product.setTotalQuantity(product.getTotalQuantity() - qty);
                        productRepository.save(product);
                    });
                }

                // Create the missing stock event
                ProductStockEvent event = new ProductStockEvent(
                        cart.getProductId(),
                        cart.getVariantId(),
                        -cart.getQuantity(),
                        StockEventSource.ORDER_DEDUCTION,
                        orderId);
                productStockEventRepository.save(event);

                repairedCount++;
                repairedItems.add(cart.getId());
            }
        }

        // Sync total_quantity for all affected CONTACT_LENS products
        for (String productId : productsToSync) {
            productRepository.findById(productId).ifPresent(productService::syncTotalQuantity);
        }

        RepairResultResponse response = new RepairResultResponse();
        response.setRepairedCount(repairedCount);
        response.setSkippedCount(skippedCount);
        response.setRepairedItems(repairedItems);
        response.setSkippedItems(skippedItems);
        return response;
    }
}
