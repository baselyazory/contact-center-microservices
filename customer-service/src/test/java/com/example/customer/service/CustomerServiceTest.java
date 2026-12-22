package com.example.customer.service;

import com.example.customer.dto.CreateCustomerRequest;
import com.example.customer.entity.Customer;
import com.example.customer.repository.CustomerRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository repository;

    @InjectMocks
    private CustomerService service;

    @Test
    void createCustomerSuccessfully() {

        CreateCustomerRequest request = new CreateCustomerRequest(
                "Basel Elyazouri",
                "0599000000",
                "basel@example.com",
                "Test customer"
        );

        when(repository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = service.create(request);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("Basel Elyazouri", result.getFullName());
        assertEquals("0599000000", result.getPhone());
        assertEquals("basel@example.com", result.getEmail());
        assertEquals("Test customer", result.getNotes());
        assertNotNull(result.getCreatedAt());

        verify(repository, times(1)).save(any(Customer.class));
    }

    @Test
    void getCustomerSuccessfully() {

        Customer customer = new Customer(
                "Basel Elyazouri",
                "0599000000",
                "basel@example.com",
                "Test customer"
        );

        when(repository.findById(customer.getId()))
                .thenReturn(Optional.of(customer));

        Customer result = service.get(customer.getId());

        assertNotNull(result);
        assertEquals(customer.getId(), result.getId());
        assertEquals(customer.getFullName(), result.getFullName());

        verify(repository, times(1)).findById(customer.getId());
    }

    @Test
    void getCustomerNotFound() {

        String customerId = "non-existing-id";

        when(repository.findById(customerId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.get(customerId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals(
                "Customer not found: " + customerId,
                exception.getReason()
        );

        verify(repository, times(1)).findById(customerId);
    }

    @Test
    void getAllCustomersSuccessfully() {

        List<Customer> customers = List.of(
                new Customer("Customer One", "0599111111",
                        "one@example.com", "First customer"),
                new Customer("Customer Two", "0599222222",
                        "two@example.com", "Second customer")
        );

        when(repository.findAll()).thenReturn(customers);

        List<Customer> result = service.all();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Customer One", result.get(0).getFullName());
        assertEquals("Customer Two", result.get(1).getFullName());

        verify(repository, times(1)).findAll();
    }
}
