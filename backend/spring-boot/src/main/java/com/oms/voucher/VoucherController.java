package com.oms.voucher;

import com.oms.common.ApiResponse;
import com.oms.voucher.dto.VoucherApplicationResponse;
import com.oms.voucher.dto.VoucherRequest;
import com.oms.voucher.dto.VoucherResponse;
import com.oms.voucher.dto.VoucherUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vouchers")
public class VoucherController {

    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VoucherResponse>> create(@Valid @RequestBody VoucherRequest request) {
        VoucherResponse response = voucherService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VoucherResponse>>> findAll(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) VoucherStatus status,
            @RequestParam(required = false) GiftCategory giftCategory) {
        List<VoucherResponse> vouchers = voucherService.findAll(code, status);
        if (giftCategory != null) {
            vouchers = vouchers.stream()
                    .filter(v -> giftCategory == v.getGiftCategory())
                    .toList();
        }
        return ResponseEntity.ok(ApiResponse.of(vouchers));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VoucherResponse>> findById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.of(voucherService.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VoucherResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody VoucherUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.of(voucherService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable String id) {
        voucherService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/applications")
    public ResponseEntity<ApiResponse<List<VoucherApplicationResponse>>> findApplicationsById(
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.of(voucherService.findByVoucherId(id)));
    }
}
