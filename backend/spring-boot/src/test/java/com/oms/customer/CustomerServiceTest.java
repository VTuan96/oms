package com.oms.customer;

import com.oms.common.PagedResponse;
import com.oms.customer.dto.CustomerRequest;
import com.oms.customer.dto.CustomerResponse;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CustomerRequest request;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId("11111111-1111-1111-1111-111111111111");
        customer.setName("Acme Corp");
        customer.setMail("acme@example.com");
        customer.setPhone("555-1234");
        customer.setAddress("123 Main St");
        customer.setType(CustomerType.COMPANY);

        request = new CustomerRequest();
        request.setName("Acme Corp");
        request.setMail("acme@example.com");
        request.setPhone("555-1234");
        request.setAddress("123 Main St");
        request.setType(CustomerType.COMPANY);
    }

    @Test
    void create_newEmail_savesAndReturnsResponse() {
        when(customerRepository.findByPhone("555-1234")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        CustomerResponse response = customerService.create(request);

        assertThat(response.getId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.getName()).isEqualTo("Acme Corp");
        assertThat(response.getMail()).isEqualTo("acme@example.com");
        assertThat(response.getType()).isEqualTo("COMPANY");
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void create_duplicateEmail_throwsIllegalArgumentException() {
        when(customerRepository.findByPhone("555-1234")).thenReturn(Optional.of(customer));

        assertThatThrownBy(() -> customerService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Phone already exists");

        verify(customerRepository, never()).save(any());
    }

    @Test
    void findById_existingId_returnsResponse() {
        when(customerRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(customer));

        CustomerResponse response = customerService.findById("11111111-1111-1111-1111-111111111111");

        assertThat(response.getId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.getName()).isEqualTo("Acme Corp");
        assertThat(response.getType()).isEqualTo("COMPANY");
    }

    @Test
    void findById_unknownId_throwsEntityNotFoundException() {
        when(customerRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findById("99999999-9999-9999-9999-999999999999"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99999999-9999-9999-9999-999999999999");
    }

    @Test
    void update_existingId_updatesAllFields() {
        CustomerRequest updateRequest = new CustomerRequest();
        updateRequest.setName("Updated Name");
        updateRequest.setMail("updated@example.com");
        updateRequest.setPhone("555-9999");
        updateRequest.setAddress("456 New Ave");
        updateRequest.setType(CustomerType.PERSON);

        Customer updated = new Customer();
        updated.setId("11111111-1111-1111-1111-111111111111");
        updated.setName("Updated Name");
        updated.setMail("updated@example.com");
        updated.setPhone("555-9999");
        updated.setAddress("456 New Ave");
        updated.setType(CustomerType.PERSON);

        when(customerRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(updated);

        CustomerResponse response = customerService.update("11111111-1111-1111-1111-111111111111", updateRequest);

        assertThat(response.getName()).isEqualTo("Updated Name");
        assertThat(response.getMail()).isEqualTo("updated@example.com");
        assertThat(response.getType()).isEqualTo("PERSON");
    }

    @Test
    void update_unknownId_throwsEntityNotFoundException() {
        when(customerRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.update("99999999-9999-9999-9999-999999999999", request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99999999-9999-9999-9999-999999999999");
    }

    @Test
    void delete_existingId_deletesCustomer() {
        when(customerRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(customer));

        customerService.delete("11111111-1111-1111-1111-111111111111");

        verify(customerRepository).delete(customer);
    }

    @Test
    void delete_unknownId_throwsEntityNotFoundException() {
        when(customerRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.delete("99999999-9999-9999-9999-999999999999"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99999999-9999-9999-9999-999999999999");
    }

    @Test
    void toResponse_mapsAllFields() {
        CustomerResponse response = customerService.toResponse(customer);

        assertThat(response.getId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.getName()).isEqualTo("Acme Corp");
        assertThat(response.getMail()).isEqualTo("acme@example.com");
        assertThat(response.getPhone()).isEqualTo("555-1234");
        assertThat(response.getAddress()).isEqualTo("123 Main St");
        assertThat(response.getType()).isEqualTo("COMPANY");
    }

    // --- filter() tests ---

    @Test
    @SuppressWarnings("unchecked")
    void filter_noFilters_returnsAllCustomers() {
        Customer person = new Customer();
        person.setId("22222222-2222-2222-2222-222222222222");
        person.setName("Bob");
        person.setMail("bob@example.com");
        person.setType(CustomerType.PERSON);

        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());
        Page<Customer> page = new PageImpl<>(List.of(customer, person), pageable, 2);

        when(customerRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        PagedResponse<CustomerResponse> result = customerService.filter(null, null, null, pageable);

        assertThat(result.getData()).hasSize(2);
        assertThat(result.getPage()).isEqualTo(0);
        assertThat(result.getSize()).isEqualTo(20);
        assertThat(result.getTotal()).isEqualTo(2);
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_nameFilter_returnsMatchingCustomers() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());
        Page<Customer> page = new PageImpl<>(List.of(customer), pageable, 1);

        when(customerRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        PagedResponse<CustomerResponse> result = customerService.filter("acme", null, null, pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getName()).isEqualTo("Acme Corp");
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_typeFilter_returnsMatchingCustomers() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());
        Page<Customer> page = new PageImpl<>(List.of(customer), pageable, 1);

        when(customerRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        PagedResponse<CustomerResponse> result = customerService.filter(null, CustomerType.COMPANY, null, pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getType()).isEqualTo("COMPANY");
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_combinedFilters_returnsMatchingCustomers() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());
        Page<Customer> page = new PageImpl<>(List.of(customer), pageable, 1);

        when(customerRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        PagedResponse<CustomerResponse> result = customerService.filter("acme", CustomerType.COMPANY, null, pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getName()).isEqualTo("Acme Corp");
        assertThat(result.getData().get(0).getType()).isEqualTo("COMPANY");
    }

    // --- phone filter tests (Requirements 3.1, 3.2, 3.3) ---

    @Test
    @SuppressWarnings("unchecked")
    void filter_withPhone_returnsMatchingCustomers() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name").ascending());
        Page<Customer> page = new PageImpl<>(List.of(customer), pageable, 1);

        when(customerRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        PagedResponse<CustomerResponse> result = customerService.filter(null, null, "555", pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getPhone()).isEqualTo("555-1234");
        assertThat(result.getTotal()).isEqualTo(1);
        verify(customerRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_withPhoneAndName_returnsCombinedFilter() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name").ascending());
        Page<Customer> page = new PageImpl<>(List.of(customer), pageable, 1);

        when(customerRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        PagedResponse<CustomerResponse> result = customerService.filter("acme", null, "555", pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getName()).isEqualTo("Acme Corp");
        assertThat(result.getData().get(0).getPhone()).isEqualTo("555-1234");
        assertThat(result.getTotal()).isEqualTo(1);
        verify(customerRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_withPhone_noMatch_returnsEmpty() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name").ascending());
        Page<Customer> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(customerRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(emptyPage);

        PagedResponse<CustomerResponse> result = customerService.filter(null, null, "999", pageable);

        assertThat(result.getData()).isEmpty();
        assertThat(result.getTotal()).isEqualTo(0);
        verify(customerRepository).findAll(any(Specification.class), eq(pageable));
    }
}
