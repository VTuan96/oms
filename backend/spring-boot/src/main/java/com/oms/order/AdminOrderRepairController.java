package com.oms.order;

import com.oms.common.ApiResponse;
import com.oms.order.dto.BrokenOrderResponse;
import com.oms.order.dto.RepairOrdersRequest;
import com.oms.order.dto.RepairResultResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/orders")
public class AdminOrderRepairController {

    private final AdminOrderRepairService adminOrderRepairService;

    public AdminOrderRepairController(AdminOrderRepairService adminOrderRepairService) {
        this.adminOrderRepairService = adminOrderRepairService;
    }

    /**
     * GET /api/v1/admin/orders/broken-stock
     * Scans all orders for broken stock records (missing ORDER_DEDUCTION events
     * for 100%-discounted DISCOUNT-voucher cart items).
     */
    @GetMapping("/broken-stock")
    public ResponseEntity<ApiResponse<List<BrokenOrderResponse>>> scanBrokenOrders() {
        return ResponseEntity.ok(ApiResponse.of(adminOrderRepairService.scanBrokenOrders()));
    }

    /**
     * POST /api/v1/admin/orders/repair-stock
     * Repairs broken orders by creating missing ProductStockEvent records and
     * decrementing stock quantities. Idempotent.
     *
     * Request body: { "orderIds": ["id1", "id2"] }
     */
    @PostMapping("/repair-stock")
    public ResponseEntity<ApiResponse<RepairResultResponse>> repairOrders(
            @RequestBody RepairOrdersRequest request) {
        return ResponseEntity.ok(ApiResponse.of(adminOrderRepairService.repairOrders(request.getOrderIds())));
    }
}
