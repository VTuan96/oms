package com.oms.customer;

import com.oms.common.PagedResponse;
import com.oms.customer.dto.CustomerRequest;
import com.oms.customer.dto.CustomerResponse;
import com.oms.order.Order;
import com.oms.order.OrderRepository;
import com.oms.order.dto.OrderSummaryResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public CustomerService(CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    public CustomerResponse create(CustomerRequest request) {
        if (customerRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new IllegalArgumentException("Phone already exists");
        }
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setMail(request.getMail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setType(request.getType());
        return toResponse(customerRepository.save(customer));
    }

    public CustomerResponse findById(String id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + id));
        return toResponse(customer);
    }

    public CustomerResponse update(String id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + id));
        customer.setName(request.getName());
        customer.setMail(request.getMail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setType(request.getType());
        return toResponse(customerRepository.save(customer));
    }

    public void delete(String id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + id));
        customerRepository.delete(customer);
    }

    public PagedResponse<CustomerResponse> filter(String name, CustomerType type, String phone, Pageable pageable) {
        Specification<Customer> spec = CustomerSpecification.withFilters(name, type, phone);
        Page<Customer> page = customerRepository.findAll(spec, pageable);
        List<CustomerResponse> list = page.getContent().stream().map(this::toResponse).toList();
        return PagedResponse.of(list, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getMail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getType() != null ? customer.getType().name() : null,
                customer.getCurrentPoint(),
                customer.getLifetimePoint()
        );
    }

    public PagedResponse<OrderSummaryResponse> getOrderHistory(String customerId, Pageable pageable) {
        if (!customerRepository.existsById(customerId)) {
            throw new EntityNotFoundException("Customer not found: " + customerId);
        }
        Page<Order> page = orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, pageable);
        List<OrderSummaryResponse> list = page.getContent().stream().map(this::toOrderSummaryResponse).toList();
        return PagedResponse.of(list, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private OrderSummaryResponse toOrderSummaryResponse(Order order) {
        OrderSummaryResponse dto = new OrderSummaryResponse();
        dto.setId(order.getId());
        dto.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
        dto.setTotalPrice(order.getTotalPrice());
        dto.setTotalQuantity(order.getTotalQuantity());
        dto.setDate(order.getCreatedAt() != null ? order.getCreatedAt().toString() : null);
        dto.setNote(order.getNote());
        dto.setCancelReason(order.getCancelReason());
        return dto;
    }
}
