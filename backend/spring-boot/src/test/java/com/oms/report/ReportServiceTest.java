package com.oms.report;

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.Cart;
import com.oms.order.CartRepository;
import com.oms.order.Order;
import com.oms.order.OrderRepository;
import com.oms.order.OrderStatus;
import com.oms.product.ProductRepository;
import com.oms.report.dto.CustomerOrderSummary;
import com.oms.report.dto.OrderReportSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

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

    private Customer customer1;
    private Customer customer2;

    @BeforeEach
    void setUp() {
        customer1 = new Customer();
        customer1.setId("11111111-1111-1111-1111-111111111111");
        customer1.setName("Alice");

        customer2 = new Customer();
        customer2.setId("22222222-2222-2222-2222-222222222222");
        customer2.setName("Bob");
    }

    private Order buildOrder(String id, String customerId, int price, int qty, LocalDateTime date) {
        Order order = new Order();
        order.setId(id);
        order.setCustomerId(customerId);
        order.setTotalPrice(price);
        order.setTotalQuantity(qty);
        order.setCreatedAt(date);
        order.setStatus(OrderStatus.DRAFT);
        return order;
    }

    @Test
    void getOrderSummary_withDateRange_returnsTotalsAndBreakdown() {
        LocalDateTime from = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 1, 31, 23, 59);

        Order o1 = buildOrder("11111111-1111-1111-1111-111111111111", customer1.getId(), 1000, 2, LocalDateTime.of(2026, 1, 5, 10, 30));
        Order o2 = buildOrder("22222222-2222-2222-2222-222222222222", customer1.getId(), 500, 1, LocalDateTime.of(2026, 1, 10, 14, 15));
        Order o3 = buildOrder("33333333-3333-3333-3333-333333333333", customer2.getId(), 2000, 3, LocalDateTime.of(2026, 1, 15, 9, 45));

        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of(o1, o2, o3));
        when(customerRepository.findById(customer1.getId())).thenReturn(Optional.of(customer1));
        when(customerRepository.findById(customer2.getId())).thenReturn(Optional.of(customer2));

        OrderReportSummary summary = reportService.getOrderSummary(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertThat(summary.getTotalOrders()).isEqualTo(3);
        assertThat(summary.getTotalRevenue()).isEqualTo(3500);
        assertThat(summary.getByCustomer()).hasSize(2);

        CustomerOrderSummary aliceSummary = summary.getByCustomer().stream()
                .filter(c -> c.getCustomerName().equals("Alice"))
                .findFirst().orElseThrow();
        assertThat(aliceSummary.getOrderCount()).isEqualTo(2);
        assertThat(aliceSummary.getTotalRevenue()).isEqualTo(1500);

        CustomerOrderSummary bobSummary = summary.getByCustomer().stream()
                .filter(c -> c.getCustomerName().equals("Bob"))
                .findFirst().orElseThrow();
        assertThat(bobSummary.getOrderCount()).isEqualTo(1);
        assertThat(bobSummary.getTotalRevenue()).isEqualTo(2000);
    }

    @Test
    void getOrderSummary_noOrders_returnsZeroTotals() {
        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of());

        OrderReportSummary summary = reportService.getOrderSummary(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertThat(summary.getTotalOrders()).isZero();
        assertThat(summary.getTotalRevenue()).isZero();
        assertThat(summary.getByCustomer()).isEmpty();
    }

    @Test
    void getOrderSummary_nullDates_usesCurrentMonth() {
        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of());

        // Should not throw; default date range is applied internally
        OrderReportSummary summary = reportService.getOrderSummary(null, null);

        assertThat(summary).isNotNull();
        assertThat(summary.getTotalOrders()).isZero();
    }

    @Test
    void exportOrdersCsv_returnsCsvWithHeaderAndRows() {
        Order o1 = buildOrder("11111111-1111-1111-1111-111111111111", customer1.getId(), 1000, 2, LocalDateTime.of(2026, 1, 5, 10, 30));
        o1.setStatus(OrderStatus.CONFIRMED);

        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of(o1));
        when(customerRepository.findById(customer1.getId())).thenReturn(Optional.of(customer1));

        byte[] csvBytes = reportService.exportOrdersCsv(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
        String csv = new String(csvBytes);

        assertThat(csv).startsWith("orderId,customerName,date,totalPrice,totalQuantity,status\n");
        assertThat(csv).contains("11111111-1111-1111-1111-111111111111,Alice,2026-01-05 10:30:00,1000,2,CONFIRMED");
    }

    @Test
    void exportOrdersCsv_noOrders_returnsHeaderOnly() {
        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of());

        byte[] csvBytes = reportService.exportOrdersCsv(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
        String csv = new String(csvBytes);

        assertThat(csv.trim()).isEqualTo("orderId,customerName,date,totalPrice,totalQuantity,status");
    }

    @Test
    void exportOrdersCsv_nullCustomer_usesEmptyName() {
        Order o1 = new Order();
        o1.setId("55555555-5555-5555-5555-555555555555");
        o1.setCustomerId(null);
        o1.setTotalPrice(300);
        o1.setTotalQuantity(1);
        o1.setCreatedAt(LocalDateTime.of(2026, 1, 10, 14, 30));
        o1.setStatus(OrderStatus.DRAFT);

        when(orderRepository.findAll(any(Specification.class))).thenReturn(List.of(o1));

        byte[] csvBytes = reportService.exportOrdersCsv(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
        String csv = new String(csvBytes);

        assertThat(csv).contains("55555555-5555-5555-5555-555555555555,,2026-01-10 14:30:00,300,1,DRAFT");
    }
}
