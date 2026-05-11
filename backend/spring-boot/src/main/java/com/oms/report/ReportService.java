package com.oms.report;

import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.order.Cart;
import com.oms.order.CartRepository;
import com.oms.order.Order;
import com.oms.order.OrderRepository;
import com.oms.order.OrderSpecification;
import com.oms.order.OrderStatus;
import com.oms.product.Product;
import com.oms.product.ProductRepository;
import com.oms.report.dto.CustomerOrderSummary;
import com.oms.report.dto.IndividualOrderRow;
import com.oms.report.dto.InventoryReportItem;
import com.oms.report.dto.OrderReportSummary;
import com.oms.report.dto.SalesReportItem;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;

    public ReportService(OrderRepository orderRepository,
                         ProductRepository productRepository,
                         CartRepository cartRepository,
                         CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.customerRepository = customerRepository;
    }

    private LocalDateTime resolveFrom(LocalDate from) {
        return from != null ? from.atStartOfDay() : LocalDate.now().withDayOfMonth(1).atStartOfDay();
    }

    private LocalDateTime resolveTo(LocalDate to) {
        LocalDate now = LocalDate.now();
        return to != null ? to.atTime(23, 59, 59) : now.withDayOfMonth(now.lengthOfMonth()).atTime(23, 59, 59);
    }

    public OrderReportSummary getOrderSummary(LocalDate from, LocalDate to) {
        return getOrderSummary(from, to, null);
    }

    public OrderReportSummary getOrderSummary(LocalDate from, LocalDate to, List<OrderStatus> statuses) {
        LocalDateTime resolvedFrom = resolveFrom(from);
        LocalDateTime resolvedTo = resolveTo(to);

        List<Order> orders = orderRepository.findAll(
                OrderSpecification.withFilters(null, resolvedFrom, resolvedTo, statuses));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        Map<String, CustomerOrderSummary> summaryMap = new LinkedHashMap<>();
        List<IndividualOrderRow> individualRows = new ArrayList<>();

        for (Order order : orders) {
            String customerId = order.getCustomerId() != null ? order.getCustomerId() : "unknown";
            Customer customer = customerId.equals("unknown") ? null
                    : customerRepository.findById(customerId).orElse(null);
            String customerName = customer != null ? customer.getName() : "Unknown";

            summaryMap.compute(customerId, (id, existing) -> {
                if (existing == null) {
                    return new CustomerOrderSummary(customerId, customerName, 1, order.getTotalPrice());
                }
                existing.setOrderCount(existing.getOrderCount() + 1);
                existing.setTotalRevenue(existing.getTotalRevenue() + order.getTotalPrice());
                return existing;
            });

            String formattedDate = order.getCreatedAt() != null
                    ? order.getCreatedAt().format(formatter) : "";
            String statusStr = order.getStatus() != null ? order.getStatus().name() : "";
            individualRows.add(new IndividualOrderRow(
                    order.getId(),
                    customerName,
                    statusStr,
                    formattedDate,
                    order.getTotalPrice()
            ));
        }

        List<CustomerOrderSummary> byCustomer = new ArrayList<>(summaryMap.values());
        int totalOrders = orders.size();
        int totalRevenue = orders.stream().mapToInt(Order::getTotalPrice).sum();

        return new OrderReportSummary(totalOrders, totalRevenue, byCustomer, individualRows);
    }

    public byte[] exportOrdersCsv(LocalDate from, LocalDate to) {
        return exportOrdersCsv(from, to, null);
    }

    public byte[] exportOrdersCsv(LocalDate from, LocalDate to, List<OrderStatus> statuses) {
        LocalDateTime resolvedFrom = resolveFrom(from);
        LocalDateTime resolvedTo = resolveTo(to);

        List<Order> orders = orderRepository.findAll(
                OrderSpecification.withFilters(null, resolvedFrom, resolvedTo, statuses));

        StringBuilder csv = new StringBuilder();
        csv.append("orderId,customerName,date,totalPrice,totalQuantity,status\n");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (Order order : orders) {
            Customer customer = order.getCustomerId() != null
                    ? customerRepository.findById(order.getCustomerId()).orElse(null) : null;
            String customerName = customer != null ? customer.getName() : "";
            String formattedDate = order.getCreatedAt() != null ? order.getCreatedAt().format(formatter) : "";
            csv.append(order.getId()).append(",")
               .append(customerName).append(",")
               .append(formattedDate).append(",")
               .append(order.getTotalPrice()).append(",")
               .append(order.getTotalQuantity()).append(",")
               .append(order.getStatus()).append("\n");
        }

        return csv.toString().getBytes();
    }

    public List<InventoryReportItem> getInventoryReport() {
        List<Product> products = productRepository.findAll(Sort.by("totalQuantity").ascending());
        return products.stream()
                .map(p -> new InventoryReportItem(p.getId(), p.getName(), p.getCode(), p.getPrice(), p.getTotalQuantity()))
                .toList();
    }

    public List<SalesReportItem> getSalesReport(LocalDate from, LocalDate to) {
        LocalDateTime resolvedFrom = resolveFrom(from);
        LocalDateTime resolvedTo = resolveTo(to);

        List<Cart> allCarts = cartRepository.findAll().stream()
                .filter(c -> c.getCreatedAt() != null
                        && !c.getCreatedAt().isBefore(resolvedFrom)
                        && !c.getCreatedAt().isAfter(resolvedTo))
                .toList();

        Map<String, Integer> soldByProduct = new LinkedHashMap<>();
        for (Cart cart : allCarts) {
            String productId = cart.getProductId() != null ? cart.getProductId() : "unknown";
            soldByProduct.merge(productId, cart.getQuantity(), Integer::sum);
        }

        List<SalesReportItem> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : soldByProduct.entrySet()) {
            String productId = entry.getKey();
            int totalSold = entry.getValue();
            Product product = productRepository.findById(productId).orElse(null);
            String name = product != null ? product.getName() : "";
            String code = product != null ? product.getCode() : "";
            result.add(new SalesReportItem(productId, name, code, totalSold));
        }

        result.sort(Comparator.comparingInt(SalesReportItem::getTotalSold).reversed());
        return result;
    }

    public byte[] exportInventoryCsv() {
        List<InventoryReportItem> items = getInventoryReport();
        StringBuilder csv = new StringBuilder();
        csv.append("productId,name,code,price,totalQuantity\n");
        for (InventoryReportItem item : items) {
            csv.append(item.getProductId()).append(",")
               .append(item.getName()).append(",")
               .append(item.getCode()).append(",")
               .append(item.getPrice()).append(",")
               .append(item.getTotalQuantity()).append("\n");
        }
        return csv.toString().getBytes();
    }

    public byte[] exportSalesCsv(LocalDate from, LocalDate to) {
        List<SalesReportItem> items = getSalesReport(from, to);
        StringBuilder csv = new StringBuilder();
        csv.append("productId,name,code,totalSold\n");
        for (SalesReportItem item : items) {
            csv.append(item.getProductId()).append(",")
               .append(item.getName()).append(",")
               .append(item.getCode()).append(",")
               .append(item.getTotalSold()).append("\n");
        }
        return csv.toString().getBytes();
    }
}
