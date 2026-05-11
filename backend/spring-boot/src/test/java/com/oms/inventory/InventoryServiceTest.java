package com.oms.inventory;

import com.oms.inventory.dto.ColumnMapping;
import com.oms.inventory.dto.InventoryRequest;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.product.ProductService;
import com.oms.product.ProductStockEventRepository;
import com.oms.product.ProductVariant;
import com.oms.product.ProductVariantRepository;
import jakarta.persistence.EntityManager;
import net.jqwik.api.*;
import org.springframework.web.multipart.MultipartFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for InventoryService — focused on product name assignment during import.
 *
 * **Validates: Requirements 4.6**
 */
@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock private XlsxParserService xlsxParserService;
    @Mock private InventoryRecordRepository inventoryRecordRepository;
    @Mock private InventoryRowRepository inventoryRowRepository;
    @Mock private ProductRepository productRepository;
    @Mock private ProductVariantRepository productVariantRepository;
    @Mock private ProductService productService;
    @Mock private ProductStockEventRepository productStockEventRepository;
    @Mock private EntityManager entityManager;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = buildService(
                xlsxParserService, inventoryRecordRepository, inventoryRowRepository,
                productRepository, productVariantRepository, productService,
                productStockEventRepository, entityManager);
    }

    // -------------------------------------------------------------------------
    // Unit tests
    // -------------------------------------------------------------------------

    @Test
    void newProduct_withProductName_usesProductNameNotCode() {
        ParsedRow row = validRow("PROD-001", "My Product Name", new BigDecimal("1.00"), 10, null);
        stubForNewProduct(productRepository, productVariantRepository,
                inventoryRecordRepository, inventoryRowRepository, productService, "PROD-001", row);

        MultipartFile file = mock(MultipartFile.class);
        when(xlsxParserService.parse(eq(file), eq(InventoryType.IMPORT), any(ColumnMapping.class))).thenReturn(List.of(row));

        inventoryService.processInventory(importRequest(), file, null);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository, atLeastOnce()).save(captor.capture());
        Product saved = captor.getAllValues().stream()
                .filter(p -> "PROD-001".equals(p.getCode()))
                .findFirst().orElseThrow();
        assertThat(saved.getName()).isEqualTo("My Product Name");
    }

    @Test
    void newProduct_withNullProductName_fallsBackToProductCode() {
        ParsedRow row = validRow("PROD-002", null, new BigDecimal("1.00"), 10, null);
        stubForNewProduct(productRepository, productVariantRepository,
                inventoryRecordRepository, inventoryRowRepository, productService, "PROD-002", row);

        MultipartFile file = mock(MultipartFile.class);
        when(xlsxParserService.parse(eq(file), eq(InventoryType.IMPORT), any(ColumnMapping.class))).thenReturn(List.of(row));

        inventoryService.processInventory(importRequest(), file, null);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository, atLeastOnce()).save(captor.capture());
        Product saved = captor.getAllValues().stream()
                .filter(p -> "PROD-002".equals(p.getCode()))
                .findFirst().orElseThrow();
        assertThat(saved.getName()).isEqualTo("PROD-002");
    }

    // -------------------------------------------------------------------------
    // Property-Based Test — Property 10
    // -------------------------------------------------------------------------

    /**
     * Property 10: New products created via import use the name from column 3.
     *
     * For any import row that introduces a new product code and has a non-empty
     * value in column 3, the InventoryService SHALL create a Product whose name
     * equals the column 3 value.
     *
     * **Validates: Requirements 4.6**
     * Tag: Feature: product-list-variant-inventory-updates, Property 10: New products created via import use the name from column 3
     */
    @Property(tries = 100)
    @Label("Property 10: New products created via import use the name from column 3")
    void newProductNameEqualsColumn3Value(@ForAll("nonEmptyProductNames") String productName,
                                          @ForAll("productCodes") String productCode) {
        // Create fresh mocks for each property iteration (jqwik doesn't run JUnit lifecycle)
        XlsxParserService parser = mock(XlsxParserService.class);
        InventoryRecordRepository recordRepo = mock(InventoryRecordRepository.class);
        InventoryRowRepository rowRepo = mock(InventoryRowRepository.class);
        ProductRepository prodRepo = mock(ProductRepository.class);
        ProductVariantRepository variantRepo = mock(ProductVariantRepository.class);
        ProductService prodService = mock(ProductService.class);
        ProductStockEventRepository stockEventRepo = mock(ProductStockEventRepository.class);
        EntityManager em = mock(EntityManager.class);

        InventoryService service = buildService(parser, recordRepo, rowRepo, prodRepo, variantRepo, prodService, stockEventRepo, em);

        ParsedRow row = validRow(productCode, productName, new BigDecimal("1.00"), 5, null);
        stubForNewProduct(prodRepo, variantRepo, recordRepo, rowRepo, prodService, productCode, row);

        MultipartFile file = mock(MultipartFile.class);
        when(parser.parse(eq(file), eq(InventoryType.IMPORT), any(ColumnMapping.class))).thenReturn(List.of(row));

        service.processInventory(importRequest(), file, null);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(prodRepo, atLeastOnce()).save(captor.capture());
        Product saved = captor.getAllValues().stream()
                .filter(p -> productCode.equals(p.getCode()))
                .findFirst().orElseThrow(() ->
                        new AssertionError("No product saved with code: " + productCode));

        assertThat(saved.getName())
                .as("Product name should equal column 3 value '%s' for code '%s'", productName, productCode)
                .isEqualTo(productName);
    }

    // -------------------------------------------------------------------------
    // Generators
    // -------------------------------------------------------------------------

    @Provide
    Arbitrary<String> nonEmptyProductNames() {
        return Arbitraries.strings()
                .withCharRange('A', 'Z')
                .withCharRange('a', 'z')
                .withCharRange('0', '9')
                .ofMinLength(1)
                .ofMaxLength(50)
                .filter(s -> !s.isBlank());
    }

    @Provide
    Arbitrary<String> productCodes() {
        return Arbitraries.strings()
                .withCharRange('A', 'Z')
                .withCharRange('0', '9')
                .ofMinLength(3)
                .ofMaxLength(20)
                .filter(s -> !s.isBlank());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static InventoryService buildService(
            XlsxParserService parser,
            InventoryRecordRepository recordRepo,
            InventoryRowRepository rowRepo,
            ProductRepository prodRepo,
            ProductVariantRepository variantRepo,
            ProductService prodService,
            ProductStockEventRepository stockEventRepo,
            EntityManager em) {
        InventoryService svc = new InventoryService(parser, recordRepo, rowRepo, prodRepo, variantRepo, prodService, stockEventRepo);
        try {
            var field = InventoryService.class.getDeclaredField("entityManager");
            field.setAccessible(true);
            field.set(svc, em);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return svc;
    }

    private static ParsedRow validRow(String code, String name, BigDecimal power, int qty, Integer price) {
        ParsedRow row = new ParsedRow();
        row.setRowNumber(1);
        row.setProductCode(code);
        row.setProductName(name);
        row.setPower(power);
        row.setQuantityInFile(qty);
        row.setPrice(price != null ? BigDecimal.valueOf(price) : null);
        return row;
    }

    private static void stubForNewProduct(
            ProductRepository prodRepo,
            ProductVariantRepository variantRepo,
            InventoryRecordRepository recordRepo,
            InventoryRowRepository rowRepo,
            ProductService prodService,
            String code,
            ParsedRow row) {

        Product savedProduct = new Product();
        savedProduct.setId("11111111-1111-1111-1111-111111111111");
        savedProduct.setCode(code);
        savedProduct.setName(row.getProductName() != null ? row.getProductName() : code);
        savedProduct.setPrice(row.getPrice() != null ? row.getPrice().intValue() : 0);

        // First call: product not found → triggers creation
        // Second call (after flush/clear): product found
        when(prodRepo.findByCode(code))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(savedProduct));

        when(prodRepo.save(any(Product.class))).thenReturn(savedProduct);
        when(prodRepo.findById(anyString())).thenReturn(Optional.of(savedProduct));

        doNothing().when(variantRepo).insertIfNotExists(anyString(), any(BigDecimal.class), anyInt());

        ProductVariant variant = new ProductVariant();
        variant.setId("11111111-1111-1111-1111-111111111111");
        variant.setProductId(savedProduct.getId());
        variant.setPower(row.getPower());
        variant.setQuantity(0);
        when(variantRepo.findByProductIdAndPowerNative(anyString(), anyString()))
                .thenReturn(Optional.of(variant));
        when(variantRepo.save(any(ProductVariant.class))).thenReturn(variant);

        InventoryRecord record = new InventoryRecord();
        record.setId("11111111-1111-1111-1111-111111111111");
        when(recordRepo.save(any(InventoryRecord.class))).thenReturn(record);
        when(recordRepo.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(record));
        when(rowRepo.saveAll(any())).thenReturn(List.of());

        doNothing().when(prodService).syncTotalQuantity(any(Product.class));
    }

    private static InventoryRequest importRequest() {
        InventoryRequest req = new InventoryRequest();
        req.setName("Test Import");
        req.setNote("note");
        req.setDate(LocalDate.now());
        req.setType(InventoryType.IMPORT);
        ColumnMapping mapping = new ColumnMapping();
        mapping.setProductCodeColumn(2);
        mapping.setPowerColumn(4);
        mapping.setQuantityColumn(5);
        req.setColumnMapping(mapping);
        return req;
    }
}
