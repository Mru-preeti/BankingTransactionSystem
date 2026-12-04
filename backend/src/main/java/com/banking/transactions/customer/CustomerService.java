package com.banking.transactions.customer;

import jakarta.persistence.EntityManager;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.banking.transactions.customer.dto.CreateCustomerRequest;
import com.banking.transactions.customer.dto.CustomerResponse;
import com.banking.transactions.customer.dto.UpdateCustomerRequest;
import com.banking.transactions.customer.exception.CustomerNotFoundException;
import com.banking.transactions.customer.exception.DuplicateCustomerException;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final EntityManager entityManager;

    public CustomerService(CustomerRepository customerRepository, EntityManager entityManager) {
        this.customerRepository = customerRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        ensureEmailIsAvailable(request.email());
        ensurePhoneNumberIsAvailable(request.phoneNumber());

        Customer customer = new Customer(
                request.fullName(),
                request.email(),
                request.phoneNumber());

        customerRepository.saveAndFlush(customer);
        entityManager.refresh(customer);
        return toResponse(customer);
    }

    public CustomerResponse getCustomerById(Long customerId) {
        return toResponse(findCustomer(customerId));
    }

    public Page<CustomerResponse> getAllCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public CustomerResponse updateCustomer(Long customerId, UpdateCustomerRequest request) {
        Customer customer = findCustomer(customerId);

        ensureEmailIsAvailableForUpdate(request.email(), customerId);
        ensurePhoneNumberIsAvailableForUpdate(request.phoneNumber(), customerId);

        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhoneNumber(request.phoneNumber());

        customerRepository.saveAndFlush(customer);
        entityManager.refresh(customer);
        return toResponse(customer);
    }

    private Customer findCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    private void ensureEmailIsAvailable(String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new DuplicateCustomerException("email");
        }
    }

    private void ensurePhoneNumberIsAvailable(String phoneNumber) {
        if (phoneNumber != null && customerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicateCustomerException("phone number");
        }
    }

    private void ensureEmailIsAvailableForUpdate(String email, Long customerId) {
        if (customerRepository.existsByEmailAndCustomerIdNot(email, customerId)) {
            throw new DuplicateCustomerException("email");
        }
    }

    private void ensurePhoneNumberIsAvailableForUpdate(String phoneNumber, Long customerId) {
        if (phoneNumber != null
                && customerRepository.existsByPhoneNumberAndCustomerIdNot(phoneNumber, customerId)) {
            throw new DuplicateCustomerException("phone number");
        }
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getCustomerId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getCreatedAt(),
                customer.getUpdatedAt());
    }
}
