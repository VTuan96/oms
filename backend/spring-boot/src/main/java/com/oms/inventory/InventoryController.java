package com.oms.inventory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oms.common.ApiResponse;
import com.oms.common.PagedResponse;
import com.oms.inventory.dto.InventoryOperationResponse;
import com.oms.inventory.dto.InventoryRecordDetail;
import com.oms.inventory.dto.InventoryRecordSummary;
import com.oms.inventory.dto.InventoryRequest;
import com.oms.inventory.dto.InventoryRowDetail;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;
    private final InventoryRecordRepository inventoryRecordRepository;
    private final InventoryRowRepository inventoryRowRepository;
    private final ObjectMapper objectMapper;

    public InventoryController(InventoryService inventoryService,
                               InventoryRecordRepository inventoryRecordRepository,
                               InventoryRowRepository inventoryRowRepository,
                               ObjectMapper objectMapper) {
        this.inventoryService = inventoryService;
        this.inventoryRecordRepository = inventoryRecordRepository;
        this.inventoryRowRepository = inventoryRowRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<InventoryOperationResponse>> submit(
            @RequestPart("metadata") String metadataJson,
            @RequestPart("file") MultipartFile file) {
        try {
            InventoryRequest request = objectMapper.readValue(metadataJson, InventoryRequest.class);
            InventoryOperationResponse response = inventoryService.processInventory(request, file, null);
            return ResponseEntity.ok(ApiResponse.of(response));
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to process inventory: " + e.getMessage(), e);
        }
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<InventoryOperationResponse>> reupload(
            @PathVariable String id,
            @RequestPart("file") MultipartFile file) {
        try {
            // Load existing record to get metadata
            InventoryRecord existing = inventoryRecordRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("InventoryRecord not found: " + id));

            InventoryRequest request = new InventoryRequest();
            request.setName(existing.getName());
            request.setNote(existing.getNote());
            request.setDate(existing.getDate());
            request.setType(existing.getType());
            // Build fixed column mapping based on the record's type
            com.oms.inventory.dto.ColumnMapping mapping = new com.oms.inventory.dto.ColumnMapping();
            if (existing.getType() == InventoryType.IMPORT) {
                mapping.setProductCodeColumn(2);
                mapping.setProductNameColumn(3);
                mapping.setPowerColumn(4);
                mapping.setQuantityColumn(5);
                mapping.setTypeColumn(6);
                mapping.setPriceColumn(7);
                mapping.setCostPriceColumn(10);
            } else {
                mapping.setProductCodeColumn(2);
                mapping.setProductNameColumn(3);
                mapping.setPowerColumn(4);
                mapping.setQuantityColumn(5);
            }
            request.setColumnMapping(mapping);

            InventoryOperationResponse response = inventoryService.processInventory(request, file, id);
            return ResponseEntity.ok(ApiResponse.of(response));
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to reupload inventory: " + e.getMessage(), e);
        }
    }

    @GetMapping
    public ResponseEntity<PagedResponse<InventoryRecordSummary>> getAll(
            @RequestParam(required = false) InventoryType type,
            @PageableDefault(sort = "date", direction = Sort.Direction.DESC, size = 20) Pageable pageable) {

        Specification<InventoryRecord> spec = (root, query, cb) -> {
            if (type != null) {
                return cb.equal(root.get("type"), type);
            }
            return null;
        };

        Page<InventoryRecord> page = inventoryRecordRepository.findAll(spec, pageable);
        List<InventoryRecordSummary> summaries = page.getContent().stream()
                .map(r -> new InventoryRecordSummary(
                        r.getId(),
                        r.getName(),
                        r.getNote(),
                        r.getDate(),
                        r.getType(),
                        r.getTotalRows(),
                        r.getSucceededCount(),
                        r.getFailedCount(),
                        r.getTotalValue()
                ))
                .toList();

        return ResponseEntity.ok(PagedResponse.of(summaries, page.getNumber(), page.getSize(), page.getTotalElements()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryRecordDetail>> getById(@PathVariable String id) {
        InventoryRecord record = inventoryRecordRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("InventoryRecord not found: " + id));

        List<InventoryRow> rows = inventoryRowRepository.findByRecordIdOrderByRowNumberAsc(id);

        List<InventoryRowDetail> rowDetails = rows.stream()
                .map(row -> new InventoryRowDetail(
                        row.getRowNumber(),
                        row.getProductCode(),
                        row.getPower(),
                        row.getQuantityInFile(),
                        row.getDeltaApplied(),
                        row.getStatus(),
                        row.getErrorDetail(),
                        row.isNew(),
                        row.isDeleted(),
                        row.getPrice(),
                        row.getCostPrice(),
                        row.getType()
                ))
                .toList();

        InventoryRecordDetail detail = new InventoryRecordDetail(
                record.getId(),
                record.getName(),
                record.getNote(),
                record.getDate(),
                record.getType(),
                record.getTotalRows(),
                record.getSucceededCount(),
                record.getFailedCount(),
                record.getTotalValue(),
                rowDetails
        );

        return ResponseEntity.ok(ApiResponse.of(detail));
    }
}
