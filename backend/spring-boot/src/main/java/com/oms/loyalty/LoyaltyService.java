package com.oms.loyalty;

import com.oms.common.PagedResponse;
import com.oms.customer.Customer;
import com.oms.customer.CustomerRepository;
import com.oms.loyalty.dto.AdjustPointsRequest;
import com.oms.loyalty.dto.PointTransactionResponse;
import com.oms.order.Order;
import com.oms.order.OrderPointStatus;
import com.oms.order.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoyaltyService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final PointTransactionRepository pointTransactionRepository;

    public LoyaltyService(CustomerRepository customerRepository,
                          OrderRepository orderRepository,
                          PointTransactionRepository pointTransactionRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.pointTransactionRepository = pointTransactionRepository;
    }

    @Retryable(retryFor = CannotAcquireLockException.class, maxAttempts = 3, backoff = @Backoff(delay = 50))
    @Transactional
    public void earnPoints(Order order) {
        if (order.getOrderPointStatus() != OrderPointStatus.PENDING) {
            return;
        }

        Customer customer = customerRepository.findByIdForUpdate(order.getCustomerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + order.getCustomerId()));

        int pointsEarned = order.getTotalPrice();

        customer.setCurrentPoint(customer.getCurrentPoint() + pointsEarned);
        customer.setLifetimePoint(customer.getLifetimePoint() + pointsEarned);
        customerRepository.save(customer);

        PointTransaction pt = new PointTransaction();
        pt.setCustomerId(customer.getId());
        pt.setOrderId(order.getId());
        pt.setType(PointTransactionType.EARN);
        pt.setPointChange(pointsEarned);
        pt.setBalanceAfter(customer.getCurrentPoint());
        pt.setStatus(PointTransactionStatus.SUCCESS);
        pt.setCreatedAt(LocalDateTime.now());
        pointTransactionRepository.save(pt);

        order.setOrderPointStatus(OrderPointStatus.EARNED);
        orderRepository.save(order);
    }

    @Retryable(retryFor = CannotAcquireLockException.class, maxAttempts = 3, backoff = @Backoff(delay = 50))
    @Transactional
    public void reversePoints(Order order) {
        if (order.getOrderPointStatus() != OrderPointStatus.EARNED) {
            return;
        }

        PointTransaction originalEarn = pointTransactionRepository
                .findByOrderIdAndTypeAndStatus(order.getId(), PointTransactionType.EARN, PointTransactionStatus.SUCCESS)
                .orElseThrow(() -> new IllegalStateException("No earned point transaction found for order: " + order.getId()));

        int originalAmount = originalEarn.getPointChange();

        Customer customer = customerRepository.findByIdForUpdate(order.getCustomerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + order.getCustomerId()));

        customer.setCurrentPoint(customer.getCurrentPoint() - originalAmount);
        customerRepository.save(customer);

        PointTransaction reversal = new PointTransaction();
        reversal.setCustomerId(customer.getId());
        reversal.setOrderId(order.getId());
        reversal.setType(PointTransactionType.REVERSE);
        reversal.setPointChange(-originalAmount);
        reversal.setBalanceAfter(customer.getCurrentPoint());
        reversal.setStatus(PointTransactionStatus.SUCCESS);
        reversal.setCreatedAt(LocalDateTime.now());
        pointTransactionRepository.save(reversal);

        originalEarn.setStatus(PointTransactionStatus.REVERSED);
        pointTransactionRepository.save(originalEarn);

        order.setOrderPointStatus(OrderPointStatus.REVERSED);
        orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public PagedResponse<PointTransactionResponse> getTransactionHistory(String customerId, Pageable pageable) {
        Page<PointTransaction> page = pointTransactionRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, pageable);
        List<PointTransactionResponse> data = page.getContent().stream()
                .map(this::toPointTransactionResponse)
                .toList();
        return PagedResponse.of(data, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Retryable(retryFor = CannotAcquireLockException.class, maxAttempts = 3, backoff = @Backoff(delay = 50))
    @Transactional
    public PointTransactionResponse adjustPoints(String customerId, AdjustPointsRequest request, String authUserEmail) {
        if (request.getAmount() == 0) {
            throw new IllegalArgumentException("Amount must not be zero");
        }

        Customer customer = customerRepository.findByIdForUpdate(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + customerId));

        if (request.getAmount() < 0 && customer.getCurrentPoint() + request.getAmount() < 0) {
            throw new IllegalStateException("Insufficient points");
        }

        customer.setCurrentPoint(customer.getCurrentPoint() + request.getAmount());
        if (request.getAmount() > 0) {
            customer.setLifetimePoint(customer.getLifetimePoint() + request.getAmount());
        }
        customerRepository.save(customer);

        PointTransaction pt = new PointTransaction();
        pt.setCustomerId(customer.getId());
        pt.setType(request.getAmount() > 0 ? PointTransactionType.ADJUST : PointTransactionType.DEDUCT);
        pt.setPointChange(request.getAmount());
        pt.setBalanceAfter(customer.getCurrentPoint());
        pt.setDescription(request.getDescription());
        pt.setStatus(PointTransactionStatus.SUCCESS);
        pt.setCreatedAt(LocalDateTime.now());
        pt.setCreatedBy(authUserEmail);
        pointTransactionRepository.save(pt);

        return toPointTransactionResponse(pt);
    }

    private PointTransactionResponse toPointTransactionResponse(PointTransaction pt) {
        return PointTransactionResponse.builder()
                .id(pt.getId())
                .customerId(pt.getCustomerId())
                .orderId(pt.getOrderId())
                .type(pt.getType().name())
                .pointChange(pt.getPointChange())
                .balanceAfter(pt.getBalanceAfter())
                .description(pt.getDescription())
                .status(pt.getStatus().name())
                .createdAt(pt.getCreatedAt() != null ? pt.getCreatedAt().toString() : null)
                .createdBy(pt.getCreatedBy())
                .build();
    }
}
