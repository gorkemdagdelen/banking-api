package com.corebanking.api.service;

import com.corebanking.api.dto.CreateCustomerRequest;
import com.corebanking.api.dto.CustomerResponse;
import com.corebanking.api.entity.Customer;
import com.corebanking.api.exception.DuplicateResourceException;
import com.corebanking.api.exception.ResourceNotFoundException;
import com.corebanking.api.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByNationalId(request.nationalId())) {
            throw new DuplicateResourceException("Customer with this national ID already exists");
        }
        if (customerRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Customer with this email already exists");
        }

        Customer customer = new Customer(
                request.nationalId(),
                request.fullName(),
                request.email()
        );
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
        return CustomerResponse.from(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(CustomerResponse::from)
                .toList();
    }
}