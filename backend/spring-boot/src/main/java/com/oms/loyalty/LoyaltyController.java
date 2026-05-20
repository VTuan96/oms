package com.oms.loyalty;

import com.oms.common.ApiResponse;
import com.oms.common.PagedResponse;
import com.oms.customer.CustomerRepository;
import com.oms.loyalty.dto.AdjustPointsRequest;
import com.oms.loyalty.dto.PointTransactionResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;
    private final CustomerRepository customerRepository;

    public LoyaltyController(LoyaltyService loyaltyService,
                             CustomerRepository customerRepository) {
        this.loyaltyService = loyaltyService;
        this.customerRepository = customerRepository;
    }

    @GetMapping("/customers/{customerId}/points/transactions")
    public ResponseEntity<PagedResponse<PointTransactionResponse>> getTransactionHistory(
            @PathVariable String customerId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC, size = 20) Pageable pageable) {
        if (!customerRepository.existsById(customerId)) {
            throw new EntityNotFoundException("Customer not found: " + customerId);
        }
        return ResponseEntity.ok(loyaltyService.getTransactionHistory(customerId, pageable));
    }

    @PostMapping("/customers/{customerId}/points/adjust")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PointTransactionResponse>> adjustPoints(
            @PathVariable String customerId,
            @Valid @RequestBody AdjustPointsRequest request) {
        String authUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        PointTransactionResponse response = loyaltyService.adjustPoints(customerId, request, authUserEmail);
        return ResponseEntity.ok(ApiResponse.of(response));
    }
}
