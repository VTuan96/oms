package com.oms.report;

import com.oms.common.ApiResponse;
import com.oms.order.OrderStatus;
import com.oms.report.dto.InventoryReportItem;
import com.oms.report.dto.OrderReportSummary;
import com.oms.report.dto.SalesReportItem;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<OrderReportSummary>> getOrderSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) List<OrderStatus> statuses) {

        OrderReportSummary summary = reportService.getOrderSummary(from, to, statuses);
        return ResponseEntity.ok(ApiResponse.of(summary));
    }

    @GetMapping("/orders/export")
    public ResponseEntity<byte[]> exportOrdersCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) List<OrderStatus> statuses) {

        byte[] csv = reportService.exportOrdersCsv(from, to, statuses);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "orders.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csv);
    }

    @GetMapping("/inventory")
    public ResponseEntity<ApiResponse<List<InventoryReportItem>>> getInventoryReport() {
        return ResponseEntity.ok(ApiResponse.of(reportService.getInventoryReport()));
    }

    @GetMapping("/sales")
    public ResponseEntity<ApiResponse<List<SalesReportItem>>> getSalesReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.of(reportService.getSalesReport(from, to)));
    }

    @GetMapping("/inventory/export")
    public ResponseEntity<byte[]> exportInventoryCsv() {
        byte[] csv = reportService.exportInventoryCsv();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "inventory.csv");
        return ResponseEntity.ok().headers(headers).body(csv);
    }

    @GetMapping("/sales/export")
    public ResponseEntity<byte[]> exportSalesCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        byte[] csv = reportService.exportSalesCsv(from, to);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "sales.csv");
        return ResponseEntity.ok().headers(headers).body(csv);
    }
}
