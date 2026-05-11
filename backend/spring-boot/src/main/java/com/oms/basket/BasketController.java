package com.oms.basket;

import com.oms.basket.dto.AddToBasketRequest;
import com.oms.basket.dto.ApplyVoucherRequest;
import com.oms.basket.dto.BasketItemResponse;
import com.oms.basket.dto.ConvertBasketRequest;
import com.oms.common.ApiResponse;
import com.oms.order.dto.OrderResponse;
import com.oms.user.User;
import com.oms.user.UserRepository;
import com.oms.voucher.VoucherService;
import com.oms.voucher.dto.VoucherApplicationResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/baskets")
public class BasketController {

    private final BasketService basketService;
    private final UserRepository userRepository;
    private final VoucherService voucherService;

    public BasketController(BasketService basketService, UserRepository userRepository,
                            VoucherService voucherService) {
        this.basketService = basketService;
        this.userRepository = userRepository;
        this.voucherService = voucherService;
    }

    private String getCurrentUserId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByMail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + email));
        return user.getId();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BasketItemResponse>> addItem(@Valid @RequestBody AddToBasketRequest request) {
        String userId = getCurrentUserId();
        BasketItemResponse response = basketService.addItem(userId, request.getProductId(), request.getVariantId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BasketItemResponse>>> getItems() {
        String userId = getCurrentUserId();
        List<BasketItemResponse> items = basketService.getItems(userId);
        return ResponseEntity.ok(ApiResponse.of(items));
    }

    @PostMapping("/convert")
    public ResponseEntity<ApiResponse<OrderResponse>> convertToOrder(@Valid @RequestBody ConvertBasketRequest request) {
        String userId = getCurrentUserId();
        OrderResponse orderResponse = basketService.convertToOrder(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(orderResponse));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeItem(@PathVariable String id) {
        String userId = getCurrentUserId();
        basketService.removeItem(userId, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearBasket() {
        String userId = getCurrentUserId();
        basketService.clearBasket(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/voucher")
    public ResponseEntity<ApiResponse<VoucherApplicationResponse>> applyVoucher(
            @PathVariable String id,
            @RequestBody ApplyVoucherRequest request) {
        VoucherApplicationResponse response = voucherService.applyToBasketItem(
                id, request.getCode(),
                request.getSelectedProductId(), request.getSelectedVariantId());
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @DeleteMapping("/{id}/voucher")
    public ResponseEntity<Void> removeVoucher(@PathVariable String id) {
        voucherService.removeFromBasketItem(id);
        return ResponseEntity.noContent().build();
    }
}
