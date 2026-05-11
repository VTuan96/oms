package com.oms.product;

import com.oms.common.ApiResponse;
import com.oms.common.PagedResponse;
import com.oms.product.dto.ProductRequest;
import com.oms.product.dto.ProductResponse;
import com.oms.product.dto.ProductStockEventResponse;
import com.oms.product.dto.StockAdjustmentRequest;
import com.oms.product.dto.VariantListItem;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<ProductResponse>> filter(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) java.util.List<java.math.BigDecimal> power,
            @RequestParam(required = false) ProductType type,
            @RequestParam(required = false) java.math.BigDecimal dia,
            @RequestParam(required = false) java.math.BigDecimal gdia,
            @RequestParam(required = false) GDiaType gdiaType,
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC, size = 20) Pageable pageable) {
        return ResponseEntity.ok(productService.filter(name, code, inStock, power, type, dia, gdia, gdiaType, pageable));
    }

    @GetMapping("/variants")
    public ResponseEntity<PagedResponse<VariantListItem>> filterVariants(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) java.util.List<java.math.BigDecimal> power,
            @PageableDefault(sort = "power", direction = Sort.Direction.ASC, size = 20) Pageable pageable) {
        return ResponseEntity.ok(productService.filterVariants(name, code, inStock, power, pageable));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> findById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.of(productService.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.of(productService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<ProductResponse>> adjustStock(
            @PathVariable String id,
            @RequestBody StockAdjustmentRequest request) {
        return ResponseEntity.ok(ApiResponse.of(productService.adjustStock(id, request.getAdjustment())));
    }

    @GetMapping("/{productId}/history")
    public ResponseEntity<PagedResponse<ProductStockEventResponse>> getInventoryHistory(
            @PathVariable String productId,
            @RequestParam(required = false) String variantId,
            @PageableDefault(page = 0, size = 20) Pageable pageable) {
        return ResponseEntity.ok(productService.getInventoryHistory(productId, variantId, pageable));
    }
}
