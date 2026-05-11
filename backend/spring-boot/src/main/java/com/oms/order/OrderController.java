package com.oms.order;

import com.oms.common.ApiResponse;
import com.oms.common.PagedResponse;
import com.oms.order.dto.CartItemResponse;
import com.oms.order.dto.CreateOrderRequest;
import com.oms.order.dto.OrderDetailResponse;
import com.oms.order.dto.OrderResponse;
import com.oms.order.dto.OrderStatusEventResponse;
import com.oms.order.dto.UpdateItemRequest;
import com.oms.order.dto.UpdateStatusRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(response));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<OrderResponse>> listOrders(
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String orderId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC, size = 20) Pageable pageable) {
        return ResponseEntity.ok(orderService.filter(customerName, from, to, orderId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> getOrder(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.of(orderService.findById(id)));
    }

    @GetMapping("/{orderId}/items")
    public ResponseEntity<ApiResponse<List<CartItemResponse>>> getItems(@PathVariable String orderId) {
        return ResponseEntity.ok(ApiResponse.of(orderService.getItems(orderId)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.of(orderService.updateStatus(id, request.getStatus(), request.getReason())));
    }

    @PatchMapping("/{orderId}/items/{itemId}")
    public ResponseEntity<ApiResponse<List<CartItemResponse>>> updateItem(
            @PathVariable String orderId,
            @PathVariable String itemId,
            @Valid @RequestBody UpdateItemRequest request) {
        return ResponseEntity.ok(ApiResponse.of(orderService.updateItem(orderId, itemId, request.getQuantity())));
    }

    @DeleteMapping("/{orderId}/items/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable String orderId, @PathVariable String itemId) {
        orderService.deleteItem(orderId, itemId);
        return ResponseEntity.noContent().build();
    }

    // Task 5.5 — GET /api/v1/orders/{orderId}/history
    @GetMapping("/{orderId}/history")
    public ResponseEntity<PagedResponse<OrderStatusEventResponse>> getStatusHistory(
            @PathVariable String orderId,
            @PageableDefault(page = 0, size = 20) Pageable pageable) {
        return ResponseEntity.ok(orderService.getStatusHistory(orderId, pageable));
    }
}
