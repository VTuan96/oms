package com.oms.inventory;

import com.oms.inventory.dto.ColumnMapping;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Service
public class XlsxParserService {

    // Fixed column positions for IMPORT (1-based)
    private static final int IMPORT_COL_TYPE        = 6;
    private static final int IMPORT_COL_PRICE       = 7;
    private static final int IMPORT_COL_COST_PRICE  = 10;
    private static final int IMPORT_COL_VALUE       = 11;
    private static final int IMPORT_COL_DIA         = 12;
    private static final int IMPORT_COL_GDIA        = 13;
    private static final int IMPORT_COL_GDIA_TYPE   = 14;

    // Fixed column positions for EXPORT (1-based)
    private static final int EXPORT_COL_PRODUCT_CODE = 2;
    private static final int EXPORT_COL_POWER        = 4;
    private static final int EXPORT_COL_QUANTITY     = 5;
    private static final int EXPORT_COL_TYPE         = 6;
    private static final int EXPORT_COL_VALUE        = 11;

    private static final Set<BigDecimal> ALLOWED_POWERS = new HashSet<>(Arrays.asList(
        new BigDecimal("0.00"), new BigDecimal("0.25"), new BigDecimal("0.50"), new BigDecimal("0.75"),
        new BigDecimal("1.00"), new BigDecimal("1.25"), new BigDecimal("1.50"), new BigDecimal("1.75"),
        new BigDecimal("2.00"), new BigDecimal("2.25"), new BigDecimal("2.50"), new BigDecimal("2.75"),
        new BigDecimal("3.00"), new BigDecimal("3.25"), new BigDecimal("3.50"), new BigDecimal("3.75"),
        new BigDecimal("4.00"), new BigDecimal("4.25"), new BigDecimal("4.50"), new BigDecimal("4.75"),
        new BigDecimal("5.00"), new BigDecimal("5.25"), new BigDecimal("5.50"), new BigDecimal("5.75"),
        new BigDecimal("6.00"), new BigDecimal("6.25"), new BigDecimal("6.50"), new BigDecimal("6.75"),
        new BigDecimal("7.00"), new BigDecimal("7.25"), new BigDecimal("7.50"), new BigDecimal("7.75"),
        new BigDecimal("8.00")
    ));

    private static final Set<BigDecimal> ALLOWED_DIA = new HashSet<>(Arrays.asList(
        new BigDecimal("14.0"), new BigDecimal("14.2"), new BigDecimal("14.5")
    ));

    private static final Set<BigDecimal> ALLOWED_GDIA = new HashSet<>(Arrays.asList(
        new BigDecimal("12.6"), new BigDecimal("12.7"), new BigDecimal("12.9"),
        new BigDecimal("13.0"), new BigDecimal("13.1"), new BigDecimal("13.2"),
        new BigDecimal("13.3"), new BigDecimal("13.6"), new BigDecimal("13.65"),
        new BigDecimal("13.9")
    ));

    private static final Set<String> ALLOWED_GDIA_TYPES = new HashSet<>(Arrays.asList(
        "NON_ENLARGING", "SLIGHTLY_ENLARGING", "MEDIUM_ENLARGING", "LARGE_ENLARGING"
    ));

    /**
     * Parse an XLSX file according to the given inventory type and column mapping.
     *
     * @param file    the uploaded XLSX file
     * @param type    IMPORT or EXPORT
     * @param mapping user-configured column mapping (used for IMPORT; ignored for EXPORT)
     * @return list of ParsedRow — all rows, each marked valid or invalid
     */
    public List<ParsedRow> parse(MultipartFile file, InventoryType type, ColumnMapping mapping) {
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".xlsx")) {
            throw new IllegalArgumentException("Only .xlsx files are accepted");
        }

        List<ParsedRow> results = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            // Start from row index 1 — row 0 is the header
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) break;

                // Sentinel check: col 1 must contain a positive numeric value — stop reading otherwise.
                // Uses DataFormatter to get the display value, which handles all cell types uniformly.
                String sentinelStr = formatter.formatCellValue(
                        row.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)).trim();
                if (sentinelStr.isBlank()) break;
                try {
                    double sentinelVal = Double.parseDouble(sentinelStr.replace(",", ""));
                    if (sentinelVal <= 0) break;
                } catch (NumberFormatException e) {
                    break;
                }

                ParsedRow parsedRow;
                if (type == InventoryType.IMPORT) {
                    parsedRow = parseImportRow(row, rowIndex, mapping, formatter, seenKeys);
                } else {
                    parsedRow = parseExportRow(row, rowIndex, formatter, seenKeys);
                }
                results.add(parsedRow);
            }

        } catch (IOException e) {
            throw new IllegalArgumentException("File is empty or unreadable", e);
        }

        return results;
    }

    /**
     * Overload for backward compatibility — defaults to IMPORT with the provided mapping.
     */
    public List<ParsedRow> parse(MultipartFile file, ColumnMapping mapping) {
        return parse(file, InventoryType.IMPORT, mapping);
    }

    // -------------------------------------------------------------------------
    // Import row parsing
    // -------------------------------------------------------------------------

    private ParsedRow parseImportRow(Row row, int rowIndex, ColumnMapping mapping,
                                     DataFormatter formatter, Set<String> seenKeys) {
        ParsedRow parsedRow = new ParsedRow();
        parsedRow.setRowNumber(rowIndex);

        // User-configured columns (1-based)
        String productCode = getCellValue(row, mapping.getProductCodeColumn(), formatter);
        String powerStr    = getCellValue(row, mapping.getPowerColumn(), formatter);
        String quantityStr = getCellValue(row, mapping.getQuantityColumn(), formatter);
        String productName = (mapping.getProductNameColumn() != null)
                ? getCellValue(row, mapping.getProductNameColumn(), formatter) : null;

        // Fixed columns
        String typeStr = getCellValue(row, IMPORT_COL_TYPE, formatter);

        parsedRow.setProductCode(productCode);
        parsedRow.setProductName(productName);
        parsedRow.setType(typeStr != null && !typeStr.isBlank() ? typeStr.trim() : null);

        // Parse price (col 7 × 1000) — read directly from cell
        parsedRow.setPrice(parseMoneyCell(row, IMPORT_COL_PRICE));

        // Parse cost_price (col 10 × 1000) — read directly from cell
        parsedRow.setCostPrice(parseMoneyCell(row, IMPORT_COL_COST_PRICE));

        // Parse value (col 11 × 1000) — read directly from cell
        parsedRow.setValue(parseMoneyCell(row, IMPORT_COL_VALUE));

        // Read dia (col 12), gdia (col 13), gdiaType (col 14)
        String diaStr      = getCellValue(row, IMPORT_COL_DIA, formatter);
        String gdiaStr     = getCellValue(row, IMPORT_COL_GDIA, formatter);
        String gdiaTypeStr = getCellValue(row, IMPORT_COL_GDIA_TYPE, formatter);

        // Collect all validation errors
        List<String> errors = new ArrayList<>();

        // Validation: product code required
        if (productCode == null || productCode.isBlank()) {
            errors.add("Product code is required");
        }

        // Validation: quantity
        int quantity = 0;
        boolean quantityValid = false;
        if (quantityStr == null || quantityStr.isBlank()) {
            errors.add("Quantity must be a valid integer");
        } else {
            try {
                quantity = Integer.parseInt(quantityStr.trim());
                quantityValid = true;
                if (quantity <= 0) {
                    errors.add("Quantity must be greater than 0");
                    quantityValid = false;
                }
            } catch (NumberFormatException e) {
                errors.add("Quantity must be a valid integer");
            }
        }
        if (quantityValid) {
            parsedRow.setQuantityInFile(quantity);
        }

        // Validation: power — skip for ACCESSORIES type
        boolean isAccessories = "ACCESSORIES".equalsIgnoreCase(parsedRow.getType());
        BigDecimal power = null;
        if (isAccessories) {
            // ACCESSORIES: no power needed — set a sentinel null, skip power validation
            parsedRow.setPower(null);
        } else if (powerStr == null || powerStr.isBlank()) {
            errors.add("Power value is not in the allowed set");
        } else {
            power = readPower(row, mapping.getPowerColumn(), powerStr);
            if (power == null || !isPowerAllowed(power)) {
                errors.add("Power value is not in the allowed set");
                power = null;
            }
        }
        if (power != null) {
            parsedRow.setPower(power);
        }

        // Validation: dia (col 12) — blank/null is accepted; non-blank must be in allowed set
        if (diaStr != null && !diaStr.isBlank()) {
            BigDecimal diaVal = parseBigDecimalSafe(diaStr);
            if (diaVal == null || !isInAllowedSet(diaVal, ALLOWED_DIA)) {
                errors.add("dia value is not in the allowed set");
            } else {
                parsedRow.setDia(diaVal);
            }
        }

        // Validation: gdia (col 13) — blank/null is accepted; non-blank must be in allowed set
        if (gdiaStr != null && !gdiaStr.isBlank()) {
            BigDecimal gdiaVal = parseBigDecimalSafe(gdiaStr);
            if (gdiaVal == null || !isInAllowedSet(gdiaVal, ALLOWED_GDIA)) {
                errors.add("gdia value is not in the allowed set");
            } else {
                parsedRow.setGdia(gdiaVal);
            }
        }

        // Validation: gdiaType (col 14) — blank/null is accepted; non-blank must be in allowed set
        if (gdiaTypeStr != null && !gdiaTypeStr.isBlank()) {
            String gdiaTypeNorm = gdiaTypeStr.trim().toUpperCase();
            if (!ALLOWED_GDIA_TYPES.contains(gdiaTypeNorm)) {
                errors.add("gdia_type value is not in the allowed set");
            } else {
                parsedRow.setGdiaType(gdiaTypeNorm);
            }
        }

        // Validation: duplicate key (only if productCode and power are valid so far)
        if (errors.isEmpty() && productCode != null && !productCode.isBlank()) {
            String key = isAccessories
                    ? productCode.trim() + "|ACCESSORIES"
                    : (power != null ? productCode.trim() + "|" + power.stripTrailingZeros().toPlainString() : null);
            if (key != null && !seenKeys.add(key)) {
                errors.add("Duplicate product code and power combination in this file");
            }
        }

        if (!errors.isEmpty()) {
            parsedRow.setErrorDetail(String.join("; ", errors));
        }

        return parsedRow;
    }

    // -------------------------------------------------------------------------
    // Export row parsing
    // -------------------------------------------------------------------------

    private ParsedRow parseExportRow(Row row, int rowIndex, DataFormatter formatter, Set<String> seenKeys) {
        ParsedRow parsedRow = new ParsedRow();
        parsedRow.setRowNumber(rowIndex);

        // Fixed columns for export
        String productCode = getCellValue(row, EXPORT_COL_PRODUCT_CODE, formatter);
        String powerStr    = getCellValue(row, EXPORT_COL_POWER, formatter);
        String quantityStr = getCellValue(row, EXPORT_COL_QUANTITY, formatter);
        String typeStr     = getCellValue(row, EXPORT_COL_TYPE, formatter);

        parsedRow.setProductCode(productCode);
        parsedRow.setType(typeStr != null && !typeStr.isBlank() ? typeStr.trim() : null);
        parsedRow.setValue(parseMoneyCell(row, EXPORT_COL_VALUE));

        List<String> errors = new ArrayList<>();

        // Validation: product code required
        if (productCode == null || productCode.isBlank()) {
            errors.add("Product code is required");
        }

        // Validation: quantity
        int quantity = 0;
        boolean quantityValid = false;
        if (quantityStr == null || quantityStr.isBlank()) {
            errors.add("Quantity must be a valid integer");
        } else {
            try {
                quantity = Integer.parseInt(quantityStr.trim());
                quantityValid = true;
                if (quantity <= 0) {
                    errors.add("Quantity must be greater than 0");
                    quantityValid = false;
                }
            } catch (NumberFormatException e) {
                errors.add("Quantity must be a valid integer");
            }
        }
        if (quantityValid) {
            parsedRow.setQuantityInFile(quantity);
        }

        // Validation: power — skip for ACCESSORIES type
        boolean isAccessories = "ACCESSORIES".equalsIgnoreCase(parsedRow.getType());
        BigDecimal power = null;
        if (isAccessories) {
            parsedRow.setPower(null);
        } else if (powerStr == null || powerStr.isBlank()) {
            errors.add("Power value is not in the allowed set");
        } else {
            power = readPower(row, EXPORT_COL_POWER, powerStr);
            if (power == null || !isPowerAllowed(power)) {
                errors.add("Power value is not in the allowed set");
                power = null;
            }
        }
        if (power != null) {
            parsedRow.setPower(power);
        }

        // Validation: duplicate key
        if (errors.isEmpty() && productCode != null && !productCode.isBlank()) {
            String key = isAccessories
                    ? productCode.trim() + "|ACCESSORIES"
                    : (power != null ? productCode.trim() + "|" + power.stripTrailingZeros().toPlainString() : null);
            if (key != null && !seenKeys.add(key)) {
                errors.add("Duplicate product code and power combination in this file");
            }
        }

        if (!errors.isEmpty()) {
            parsedRow.setErrorDetail(String.join("; ", errors));
        }

        return parsedRow;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Reads a money/value cell: reads the raw numeric value directly (bypassing DataFormatter),
     * multiplies by 1000, returns as BigDecimal.
     * Returns null if the cell is blank or not a valid number.
     */
    private BigDecimal parseMoneyCell(Row row, int colIndex) {
        Cell cell = row.getCell(colIndex - 1, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return null;
        try {
            double d;
            if (cell.getCellType() == CellType.NUMERIC || cell.getCellType() == CellType.FORMULA) {
                d = cell.getNumericCellValue();
            } else {
                String raw = cell.getStringCellValue().trim();
                if (raw.isBlank()) return null;
                // Strip commas used as thousands separators
                raw = raw.replace(",", "");
                d = Double.parseDouble(raw);
            }
            return BigDecimal.valueOf(Math.round(d * 1000));
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal parseMoneyCell(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            String cleaned = raw.trim().replace(",", "");
            double d = Double.parseDouble(cleaned);
            return BigDecimal.valueOf(Math.round(d * 1000));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean isPowerAllowed(BigDecimal power) {
        return ALLOWED_POWERS.stream().anyMatch(p -> p.compareTo(power) == 0);
    }

    private boolean isInAllowedSet(BigDecimal value, Set<BigDecimal> allowedSet) {
        return allowedSet.stream().anyMatch(v -> v.compareTo(value) == 0);
    }

    private BigDecimal parseBigDecimalSafe(String str) {
        if (str == null || str.isBlank()) return null;
        try {
            return new BigDecimal(str.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Reads power from a cell, rounding to 2 decimal places to handle floating-point
     * representation issues (e.g. 1.2500000000000002 → 1.25).
     * Returns null if the cell is blank or unparseable.
     */
    private BigDecimal readPower(Row row, int colIndex, String fallbackStr) {
        Cell cell = row.getCell(colIndex - 1, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell != null && (cell.getCellType() == CellType.NUMERIC || cell.getCellType() == CellType.FORMULA)) {
            double raw = cell.getNumericCellValue();
            return BigDecimal.valueOf(Math.round(raw * 100), 2);
        }
        if (fallbackStr == null || fallbackStr.isBlank()) return null;
        try {
            return new BigDecimal(fallbackStr.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String getCellValue(Row row, int colIndex, DataFormatter formatter) {
        // colIndex is 1-based; Apache POI uses 0-based
        Cell cell = row.getCell(colIndex - 1, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return null;
        return formatter.formatCellValue(cell).trim();
    }
}
