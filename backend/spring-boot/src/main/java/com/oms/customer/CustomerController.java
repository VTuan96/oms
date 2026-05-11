package com.oms.customer;

import com.oms.common.ApiResponse;
import com.oms.common.PagedResponse;
import com.oms.customer.dto.CustomerRequest;
import com.oms.customer.dto.CustomerResponse;
import com.oms.order.dto.OrderSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> create(@Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(response));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<CustomerResponse>> filter(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) CustomerType type,
            @RequestParam(required = false) String phone,
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC, size = 20) Pageable pageable) {
        Pageable effective = (phone != null && !phone.isBlank() && pageable.getPageSize() == 20)
                ? PageRequest.of(pageable.getPageNumber(), 10, pageable.getSort())
                : pageable;
        return ResponseEntity.ok(customerService.filter(name, type, phone, effective));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> findById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.of(customerService.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(ApiResponse.of(customerService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{customerId}/orders")
    public ResponseEntity<PagedResponse<OrderSummaryResponse>> getOrderHistory(
            @PathVariable String customerId,
            @PageableDefault(page = 0, size = 20) Pageable pageable) {
        return ResponseEntity.ok(customerService.getOrderHistory(customerId, pageable));
    }
}
