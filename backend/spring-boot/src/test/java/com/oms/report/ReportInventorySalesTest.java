package com.oms.report;

import com.oms.customer.CustomerRepository;
import com.oms.order.Cart;
import com.oms.order.CartRepository;
import com.oms.order.OrderRepository;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.report.dto.InventoryReportItem;
import com.oms.report.dto.SalesReportItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportInventorySalesTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private ReportService reportService;

    private Product productA;
    private Product productB;

    @BeforeEach
    void setUp() {
        productA = new Product();
        productA.setId("11111111-1111-1111-1111-111111111111");
        productA.setName("Widget");
        productA.setCode("WGT-01");
        productA.setPrice(100);
        productA.setTotalQuantity(5);

        productB = new Product();
        productB.setId("22222222-2222-2222-2222-222222222222");
        productB.setName("Gadget");
        productB.setCode("GDG-01");
        productB.setPrice(200);
        productB.setTotalQuantity(20);
    }

    // --- Inventory Report ---

    @Test
    void getInventoryReport_returnsSortedByStockAscending() {
        when(productRepository.findAll(Sort.by("totalQuantity").ascending()))
                .thenReturn(List.of(productA, productB)); // A has totalQuantity=5, B has totalQuantity=20

        List<InventoryReportItem> result = reportService.getInventoryReport();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getProductId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(result.get(0).getName()).isEqualTo("Widget");
        assertThat(result.get(0).getCode()).isEqualTo("WGT-01");
        assertThat(result.get(0).getPrice()).isEqualTo(100);
        assertThat(result.get(0).getTotalQuantity()).isEqualTo(5);
        assertThat(result.get(1).getProductId()).isEqualTo("22222222-2222-2222-2222-222222222222");
    }

    @Test
    void getInventoryReport_emptyProducts_returnsEmptyList() {
        when(productRepository.findAll(Sort.by("totalQuantity").ascending()))
                .thenReturn(List.of());

        List<InventoryReportItem> result = reportService.getInventoryReport();

        assertThat(result).isEmpty();
    }

    @Test
    void exportInventoryCsv_containsHeaderAndRows() {
        when(productRepository.findAll(Sort.by("totalQuantity").ascending()))
                .thenReturn(List.of(productA));

        byte[] csvBytes = reportService.exportInventoryCsv();
        String csv = new String(csvBytes);

        assertThat(csv).startsWith("productId,name,code,price,totalQuantity\n");
        assertThat(csv).contains("11111111-1111-1111-1111-111111111111,Widget,WGT-01,100,5");
    }

    @Test
    void exportInventoryCsv_noProducts_returnsHeaderOnly() {
        when(productRepository.findAll(Sort.by("totalQuantity").ascending())).thenReturn(List.of());

        byte[] csvBytes = reportService.exportInventoryCsv();
        String csv = new String(csvBytes);

        assertThat(csv.trim()).isEqualTo("productId,name,code,price,totalQuantity");
    }

    // --- Sales Report ---

    private Cart buildCart(String productId, int quantity) {
        Cart cart = new Cart();
        cart.setProductId(productId);
        cart.setQuantity(quantity);
        // Set createdAt to today so it falls within the default date range (current month)
        cart.setCreatedAt(java.time.LocalDateTime.now());
        return cart;
    }

    @Test
    void getSalesReport_groupsByProductAndSortsByTotalSoldDesc() {
        when(cartRepository.findAll()).thenReturn(List.of(
                buildCart("11111111-1111-1111-1111-111111111111", 3),
                buildCart("22222222-2222-2222-2222-222222222222", 10),
                buildCart("11111111-1111-1111-1111-111111111111", 2)
        ));
        when(productRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(productA));
        when(productRepository.findById("22222222-2222-2222-2222-222222222222")).thenReturn(Optional.of(productB));

        List<SalesReportItem> result = reportService.getSalesReport(null, null);

        assertThat(result).hasSize(2);
        // productB sold 10, productA sold 5 → B first
        assertThat(result.get(0).getProductId()).isEqualTo("22222222-2222-2222-2222-222222222222");
        assertThat(result.get(0).getTotalSold()).isEqualTo(10);
        assertThat(result.get(1).getProductId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(result.get(1).getTotalSold()).isEqualTo(5);
    }

    @Test
    void getSalesReport_noCarts_returnsEmptyList() {
        when(cartRepository.findAll()).thenReturn(List.of());

        List<SalesReportItem> result = reportService.getSalesReport(null, null);

        assertThat(result).isEmpty();
    }

    @Test
    void getSalesReport_unknownProduct_usesEmptyNameAndCode() {
        when(cartRepository.findAll()).thenReturn(List.of(buildCart("99999999-9999-9999-9999-999999999999", 4)));
        when(productRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        List<SalesReportItem> result = reportService.getSalesReport(null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEmpty();
        assertThat(result.get(0).getCode()).isEmpty();
        assertThat(result.get(0).getTotalSold()).isEqualTo(4);
    }

    @Test
    void exportSalesCsv_containsHeaderAndRows() {
        when(cartRepository.findAll()).thenReturn(List.of(buildCart("11111111-1111-1111-1111-111111111111", 7)));
        when(productRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(productA));

        byte[] csvBytes = reportService.exportSalesCsv(null, null);
        String csv = new String(csvBytes);

        assertThat(csv).startsWith("productId,name,code,totalSold\n");
        assertThat(csv).contains("11111111-1111-1111-1111-111111111111,Widget,WGT-01,7");
    }

    @Test
    void exportSalesCsv_noCarts_returnsHeaderOnly() {
        when(cartRepository.findAll()).thenReturn(List.of());

        byte[] csvBytes = reportService.exportSalesCsv(null, null);
        String csv = new String(csvBytes);

        assertThat(csv.trim()).isEqualTo("productId,name,code,totalSold");
    }
}
