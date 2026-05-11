package com.oms.inventory;

import com.oms.inventory.dto.FailedRowResult;
import com.oms.inventory.dto.InventoryOperationResponse;
import com.oms.inventory.dto.InventoryRequest;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductService;
import com.oms.product.ProductStockEvent;
import com.oms.product.ProductStockEventRepository;
import com.oms.product.ProductType;
import com.oms.product.ProductVariant;
import com.oms.product.ProductVariantRepository;
import com.oms.product.StockEventSource;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    @PersistenceContext
    private EntityManager entityManager;

    private final XlsxParserService xlsxParserService;
    private final InventoryRecordRepository inventoryRecordRepository;
    private final InventoryRowRepository inventoryRowRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductService productService;
    private final ProductStockEventRepository productStockEventRepository;

    public InventoryService(XlsxParserService xlsxParserService,
                            InventoryRecordRepository inventoryRecordRepository,
                            InventoryRowRepository inventoryRowRepository,
                            ProductRepository productRepository,
                            ProductVariantRepository productVariantRepository,
                            ProductService productService,
                            ProductStockEventRepository productStockEventRepository) {
        this.xlsxParserService = xlsxParserService;
        this.inventoryRecordRepository = inventoryRecordRepository;
        this.inventoryRowRepository = inventoryRowRepository;
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.productService = productService;
        this.productStockEventRepository = productStockEventRepository;
    }

    @Transactional
    public InventoryOperationResponse processInventory(InventoryRequest request, MultipartFile file, String existingRecordId) {
        // Step 1: Parse XLSX
        InventoryType effectiveType = (request.getType() != null) ? request.getType() : InventoryType.IMPORT;
        List<ParsedRow> parsedRows = xlsxParserService.parse(file, effectiveType, request.getColumnMapping());

        // Step 2: Determine sign (+1 for IMPORT, -1 for EXPORT)
        LocalDate effectiveDate = (request.getDate() != null) ? request.getDate() : LocalDate.now();
        int sign = (effectiveType == InventoryType.IMPORT) ? 1 : -1;

        // Step 3: Load prior rows or create new record
        InventoryRecord record;
        List<InventoryRow> rows = new ArrayList<>();
        Map<String, InventoryRow> priorMap = new HashMap<>();

        if (existingRecordId != null) {
            record = inventoryRecordRepository.findById(existingRecordId)
                    .orElseThrow(() -> new EntityNotFoundException("InventoryRecord not found: " + existingRecordId));
            List<InventoryRow> priorRows = inventoryRowRepository
                    .findByRecordAndStatusAndIsDeleted(record, RowStatus.SUCCEEDED, false);
            for (InventoryRow row : priorRows) {
                String priorKey = BigDecimal.ZERO.compareTo(row.getPower()) == 0 && row.getType() != null && row.getType().equalsIgnoreCase("ACCESSORIES")
                        ? row.getProductCode() + "|ACCESSORIES"
                        : row.getProductCode() + "|" + normalizeScale(row.getPower());
                priorMap.put(priorKey, row);
            }
            // Delete ALL existing rows for this record before saving the new set
            inventoryRowRepository.deleteAll(inventoryRowRepository.findByRecord(record));
            entityManager.flush();
            entityManager.clear();
            record = inventoryRecordRepository.findById(existingRecordId).orElseThrow();
        } else {
            record = new InventoryRecord();
            record.setName(request.getName());
            record.setNote(request.getNote());
            record.setDate(effectiveDate);
            record.setType(effectiveType);
            record.setCreatedAt(LocalDateTime.now());
            // Save new record first so it gets an ID before rows reference it
            record = inventoryRecordRepository.save(record);
            entityManager.flush();
            entityManager.clear();
            record = inventoryRecordRepository.findById(record.getId()).orElseThrow();
        }

        Set<String> affectedProductIds = new HashSet<>();
        List<ProductStockEvent> stockEvents = new ArrayList<>();
        StockEventSource eventSource = (effectiveType == InventoryType.IMPORT)
                ? StockEventSource.INVENTORY_IMPORT
                : StockEventSource.INVENTORY_EXPORT;

        // For IMPORT: track first-row lens geometry per product code (first-row-wins)
        Map<String, BigDecimal> firstDiaByCode     = new HashMap<>();
        Map<String, BigDecimal> firstGdiaByCode    = new HashMap<>();
        Map<String, String>     firstGdiaTypeByCode = new HashMap<>();

        // Step 4: Process each parsed row
        BigDecimal totalValue = BigDecimal.ZERO;
        for (ParsedRow parsedRow : parsedRows) {
            if (parsedRow.isValid()) {
                boolean isAccessoriesRow = "ACCESSORIES".equalsIgnoreCase(parsedRow.getType());
                String rowKey = isAccessoriesRow
                        ? parsedRow.getProductCode() + "|ACCESSORIES"
                        : parsedRow.getProductCode() + "|" + normalizeScale(parsedRow.getPower());
                InventoryRow priorRow = priorMap.get(rowKey);

                int delta = (priorRow == null)
                        ? parsedRow.getQuantityInFile()
                        : parsedRow.getQuantityInFile() - priorRow.getQuantityInFile();
                boolean isNew = (priorRow == null);
                int stockChange = sign * delta;

                // Flush + clear so all subsequent queries see the latest DB state
                entityManager.flush();
                entityManager.clear();

                if (effectiveType == InventoryType.EXPORT) {
                    // Export: look up existing product and variant — fail row if not found
                    Product product = productRepository.findByCode(parsedRow.getProductCode()).orElse(null);
                    if (product == null) {
                        InventoryRow failedRow = new InventoryRow();
                        failedRow.setRecord(record);
                        failedRow.setRowNumber(parsedRow.getRowNumber());
                        failedRow.setProductCode(parsedRow.getProductCode());
                        failedRow.setPower(parsedRow.getPower() != null ? parsedRow.getPower() : BigDecimal.ZERO);
                        failedRow.setQuantityInFile(parsedRow.getQuantityInFile());
                        failedRow.setDeltaApplied(0);
                        failedRow.setStatus(RowStatus.FAILED);
                        failedRow.setErrorDetail("Product or variant not found");
                        failedRow.setNew(false);
                        failedRow.setDeleted(false);
                        rows.add(failedRow);
                        continue;
                    }

                    final String productId = product.getId();
                    final BigDecimal powerForRow = parsedRow.getPower();
                    boolean isAccessoriesExport = "ACCESSORIES".equalsIgnoreCase(parsedRow.getType())
                            || (product.getType() != null && product.getType().name().equalsIgnoreCase("ACCESSORIES"));

                    if (isAccessoriesExport) {
                        // ACCESSORIES export: deduct from product totalQuantity directly
                        product.setTotalQuantity(product.getTotalQuantity() + stockChange);
                        productRepository.save(product);
                        affectedProductIds.add(productId);
                        stockEvents.add(new ProductStockEvent(productId, null, stockChange, eventSource, record.getId()));
                    } else {
                        ProductVariant variant = productVariantRepository
                                .findByProductIdAndPowerNative(productId, powerForRow.toPlainString())
                                .orElse(null);
                        if (variant == null) {
                            InventoryRow failedRow = new InventoryRow();
                            failedRow.setRecord(record);
                            failedRow.setRowNumber(parsedRow.getRowNumber());
                            failedRow.setProductCode(parsedRow.getProductCode());
                            failedRow.setPower(powerForRow != null ? powerForRow : BigDecimal.ZERO);
                            failedRow.setQuantityInFile(parsedRow.getQuantityInFile());
                            failedRow.setDeltaApplied(0);
                            failedRow.setStatus(RowStatus.FAILED);
                            failedRow.setErrorDetail("Product or variant not found");
                            failedRow.setNew(false);
                            failedRow.setDeleted(false);
                            rows.add(failedRow);
                            continue;
                        }
                        variant.setQuantity(variant.getQuantity() + stockChange);
                        productVariantRepository.save(variant);
                        affectedProductIds.add(productId);
                        stockEvents.add(new ProductStockEvent(productId, variant.getId(), stockChange, eventSource, record.getId()));
                    }

                    // Export snapshot: look up from product
                    BigDecimal snapshotPrice = BigDecimal.valueOf(product.getPrice());
                    BigDecimal snapshotCostPrice = product.getCostPrice();
                    String snapshotType = product.getType() != null ? product.getType().name() : null;

                    // Accumulate total value from col 11 (already ×1000)
                    if (parsedRow.getValue() != null) {
                        totalValue = totalValue.add(parsedRow.getValue());
                    }

                    InventoryRow invRow = new InventoryRow();
                    invRow.setRecord(record);
                    invRow.setRowNumber(parsedRow.getRowNumber());
                    invRow.setProductCode(parsedRow.getProductCode());
                    invRow.setPower(powerForRow != null ? powerForRow : BigDecimal.ZERO);
                    invRow.setQuantityInFile(parsedRow.getQuantityInFile());
                    invRow.setDeltaApplied(delta);
                    invRow.setStatus(RowStatus.SUCCEEDED);
                    invRow.setNew(isNew);
                    invRow.setDeleted(false);
                    invRow.setPrice(snapshotPrice);
                    invRow.setCostPrice(snapshotCostPrice);
                    invRow.setType(snapshotType);
                    rows.add(invRow);

                } else {
                    // Import: first-row-wins for lens geometry (dia/gdia/gdiaType) per product code
                    String importCode = parsedRow.getProductCode() != null ? parsedRow.getProductCode().trim() : "";
                    if (!importCode.isBlank()) {
                        if (!firstDiaByCode.containsKey(importCode)) {
                            // First row for this product code — record its lens geometry values
                            firstDiaByCode.put(importCode, parsedRow.getDia());
                            firstGdiaByCode.put(importCode, parsedRow.getGdia());
                            firstGdiaTypeByCode.put(importCode, parsedRow.getGdiaType());
                        } else {
                            // Subsequent row — check consistency
                            List<String> consistencyErrors = new ArrayList<>();
                            BigDecimal firstDia = firstDiaByCode.get(importCode);
                            BigDecimal firstGdia = firstGdiaByCode.get(importCode);
                            String firstGdiaType = firstGdiaTypeByCode.get(importCode);

                            if (!bigDecimalEquals(firstDia, parsedRow.getDia())) {
                                consistencyErrors.add("Inconsistent dia values for product code " + importCode);
                            }
                            if (!bigDecimalEquals(firstGdia, parsedRow.getGdia())) {
                                consistencyErrors.add("Inconsistent gdia values for product code " + importCode);
                            }
                            if (!stringEquals(firstGdiaType, parsedRow.getGdiaType())) {
                                consistencyErrors.add("Inconsistent gdia_type values for product code " + importCode);
                            }

                            if (!consistencyErrors.isEmpty()) {
                                InventoryRow failedRow = new InventoryRow();
                                failedRow.setRecord(record);
                                failedRow.setRowNumber(parsedRow.getRowNumber());
                                failedRow.setProductCode(parsedRow.getProductCode() != null ? parsedRow.getProductCode() : "");
                                failedRow.setPower(parsedRow.getPower() != null ? parsedRow.getPower() : BigDecimal.ZERO);
                                failedRow.setQuantityInFile(parsedRow.getQuantityInFile());
                                failedRow.setDeltaApplied(0);
                                failedRow.setStatus(RowStatus.FAILED);
                                failedRow.setErrorDetail(String.join("; ", consistencyErrors));
                                failedRow.setNew(false);
                                failedRow.setDeleted(false);
                                rows.add(failedRow);
                                continue;
                            }
                        }
                    }

                    // Import: look up or create Product
                    Product product = productRepository.findByCode(parsedRow.getProductCode()).orElse(null);
                    if (product == null) {
                        product = new Product();
                        product.setCode(parsedRow.getProductCode());
                        product.setName(parsedRow.getProductName() != null ? parsedRow.getProductName() : parsedRow.getProductCode());
                        if (parsedRow.getPrice() != null) {
                            product.setPrice(parsedRow.getPrice().intValue());
                        }
                        if (parsedRow.getCostPrice() != null) {
                            product.setCostPrice(parsedRow.getCostPrice());
                        }
                        if (parsedRow.getType() != null) {
                            product.setType(parseProductType(parsedRow.getType()));
                        }
                        product = productRepository.save(product);
                        entityManager.flush();
                        entityManager.clear();
                        product = productRepository.findByCode(parsedRow.getProductCode()).orElseThrow();
                    } else {
                        // Update product metadata from import row
                        if (parsedRow.getPrice() != null) {
                            product.setPrice(parsedRow.getPrice().intValue());
                        }
                        if (parsedRow.getCostPrice() != null) {
                            product.setCostPrice(parsedRow.getCostPrice());
                        }
                        if (parsedRow.getType() != null) {
                            product.setType(parseProductType(parsedRow.getType()));
                        }
                        productRepository.save(product);
                        entityManager.flush();
                        entityManager.clear();
                        product = productRepository.findByCode(parsedRow.getProductCode()).orElseThrow();
                    }

                    // Apply first-row lens geometry to CONTACT_LENS products
                    if (product.getType() == ProductType.CONTACT_LENS && !importCode.isBlank()) {
                        product.setDia(firstDiaByCode.get(importCode));
                        product.setGdia(firstGdiaByCode.get(importCode));
                        String gdiaTypeStr = firstGdiaTypeByCode.get(importCode);
                        product.setGdiaType(gdiaTypeStr != null ? parseGdiaType(gdiaTypeStr) : null);
                        productRepository.save(product);
                        entityManager.flush();
                        entityManager.clear();
                        product = productRepository.findByCode(parsedRow.getProductCode()).orElseThrow();
                    }

                    final BigDecimal powerForRow = parsedRow.getPower();
                    final String productId = product.getId();
                    boolean isAccessories = "ACCESSORIES".equalsIgnoreCase(parsedRow.getType());

                    if (isAccessories) {
                        // ACCESSORIES: update totalQuantity directly on the product, no variant
                        product.setTotalQuantity(product.getTotalQuantity() + stockChange);
                        productRepository.save(product);
                        affectedProductIds.add(productId);
                        stockEvents.add(new ProductStockEvent(productId, null, stockChange, eventSource, record.getId()));
                    } else {
                        productVariantRepository.insertIfNotExists(productId, powerForRow, 0);
                        entityManager.flush();
                        entityManager.clear();

                        ProductVariant variant = productVariantRepository.findByProductIdAndPowerNative(productId, powerForRow.toPlainString())
                                .orElseThrow(() -> new IllegalStateException(
                                        "Variant not found after upsert for product " + productId + " power " + powerForRow));

                        variant.setQuantity(variant.getQuantity() + stockChange);
                        productVariantRepository.save(variant);
                        affectedProductIds.add(productId);
                        stockEvents.add(new ProductStockEvent(productId, variant.getId(), stockChange, eventSource, record.getId()));
                    }

                    // Import snapshot: read from parsed row
                    BigDecimal snapshotPrice = parsedRow.getPrice();
                    BigDecimal snapshotCostPrice = parsedRow.getCostPrice();
                    String snapshotType = parsedRow.getType();

                    // Accumulate total value from col 11 (already ×1000)
                    if (parsedRow.getValue() != null) {
                        totalValue = totalValue.add(parsedRow.getValue());
                    }

                    InventoryRow invRow = new InventoryRow();
                    invRow.setRecord(record);
                    invRow.setRowNumber(parsedRow.getRowNumber());
                    invRow.setProductCode(parsedRow.getProductCode());
                    invRow.setPower(powerForRow != null ? powerForRow : BigDecimal.ZERO);
                    invRow.setQuantityInFile(parsedRow.getQuantityInFile());
                    invRow.setDeltaApplied(delta);
                    invRow.setStatus(RowStatus.SUCCEEDED);
                    invRow.setNew(isNew);
                    invRow.setDeleted(false);
                    invRow.setPrice(snapshotPrice);
                    invRow.setCostPrice(snapshotCostPrice);
                    invRow.setType(snapshotType);
                    rows.add(invRow);
                }

            } else {
                InventoryRow invRow = new InventoryRow();
                invRow.setRecord(record);
                invRow.setRowNumber(parsedRow.getRowNumber());
                invRow.setProductCode(parsedRow.getProductCode() != null ? parsedRow.getProductCode() : "");
                invRow.setPower(parsedRow.getPower() != null ? parsedRow.getPower() : BigDecimal.ZERO);
                invRow.setQuantityInFile(parsedRow.getQuantityInFile());
                invRow.setDeltaApplied(0);
                invRow.setStatus(RowStatus.FAILED);
                invRow.setErrorDetail(parsedRow.getErrorDetail());
                invRow.setNew(false);
                invRow.setDeleted(false);
                rows.add(invRow);
            }
        }

        // Step 5: Handle removed prior rows
        Set<String> newValidKeys = parsedRows.stream()
                .filter(ParsedRow::isValid)
                .map(r -> "ACCESSORIES".equalsIgnoreCase(r.getType())
                        ? r.getProductCode() + "|ACCESSORIES"
                        : r.getProductCode() + "|" + normalizeScale(r.getPower()))
                .collect(Collectors.toSet());

        for (Map.Entry<String, InventoryRow> entry : priorMap.entrySet()) {
            if (!newValidKeys.contains(entry.getKey())) {
                InventoryRow priorRow = entry.getValue();
                int reversalStockChange = sign * (-priorRow.getQuantityInFile());

                entityManager.flush();
                entityManager.clear();

                Product product = productRepository.findByCode(priorRow.getProductCode()).orElse(null);
                if (product != null) {
                    boolean priorIsAccessories = "ACCESSORIES".equalsIgnoreCase(priorRow.getType())
                            || (product.getType() != null && product.getType() == com.oms.product.ProductType.ACCESSORIES);
                    if (priorIsAccessories) {
                        product.setTotalQuantity(product.getTotalQuantity() + reversalStockChange);
                        productRepository.save(product);
                        affectedProductIds.add(product.getId());
                        stockEvents.add(new ProductStockEvent(product.getId(), null, reversalStockChange, eventSource, record.getId()));
                    } else if (priorRow.getPower() != null) {
                        ProductVariant variant = productVariantRepository
                                .findByProductIdAndPowerNative(product.getId(), priorRow.getPower().toPlainString())
                                .orElse(null);
                        if (variant != null) {
                            variant.setQuantity(variant.getQuantity() + reversalStockChange);
                            productVariantRepository.save(variant);
                            affectedProductIds.add(product.getId());
                            stockEvents.add(new ProductStockEvent(product.getId(), variant.getId(), reversalStockChange, eventSource, record.getId()));
                        }
                    }
                }

                InventoryRow deletedRow = new InventoryRow();
                deletedRow.setRecord(record);
                deletedRow.setRowNumber(priorRow.getRowNumber());
                deletedRow.setProductCode(priorRow.getProductCode());
                deletedRow.setPower(priorRow.getPower());
                deletedRow.setQuantityInFile(priorRow.getQuantityInFile());
                deletedRow.setDeltaApplied(-priorRow.getQuantityInFile());
                deletedRow.setStatus(RowStatus.SUCCEEDED);
                deletedRow.setNew(false);
                deletedRow.setDeleted(true);
                rows.add(deletedRow);
            }
        }

        // Step 6: Update record counts and total value
        long succeededCount = rows.stream()
                .filter(r -> r.getStatus() == RowStatus.SUCCEEDED && !r.isDeleted()).count();
        long failedCount = rows.stream()
                .filter(r -> r.getStatus() == RowStatus.FAILED).count();
        record.setTotalRows((int) (succeededCount + failedCount));
        record.setSucceededCount((int) succeededCount);
        record.setFailedCount((int) failedCount);
        record.setTotalValue(totalValue);

        // Step 7: Save record then rows
        entityManager.flush();
        entityManager.clear();
        inventoryRecordRepository.save(record);
        inventoryRowRepository.saveAll(rows);
        productStockEventRepository.saveAll(stockEvents);

        // Step 8: Sync totalQuantity for all affected products
        for (String productId : affectedProductIds) {
            Product p = productRepository.findById(productId).orElse(null);
            if (p != null) {
                productService.syncTotalQuantity(p);
            }
        }

        // Step 9: Build response
        List<FailedRowResult> failedRows = rows.stream()
                .filter(r -> r.getStatus() == RowStatus.FAILED)
                .map(r -> new FailedRowResult(r.getRowNumber(), r.getErrorDetail()))
                .toList();

        return new InventoryOperationResponse(record.getId(), record.getTotalRows(),
                record.getSucceededCount(), record.getFailedCount(), record.getTotalValue(), failedRows);
    }

    private String normalizeScale(BigDecimal value) {
        if (value == null) return "0";
        return value.stripTrailingZeros().toPlainString();
    }

    private ProductType parseProductType(String typeStr) {
        if (typeStr == null) return ProductType.CONTACT_LENS;
        try {
            return ProductType.valueOf(typeStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ProductType.CONTACT_LENS;
        }
    }

    private com.oms.product.GDiaType parseGdiaType(String gdiaTypeStr) {
        if (gdiaTypeStr == null) return null;
        try {
            return com.oms.product.GDiaType.valueOf(gdiaTypeStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Null-safe BigDecimal equality using compareTo (ignores scale differences). */
    private boolean bigDecimalEquals(BigDecimal a, BigDecimal b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.compareTo(b) == 0;
    }

    /** Null-safe String equality. */
    private boolean stringEquals(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }
}
