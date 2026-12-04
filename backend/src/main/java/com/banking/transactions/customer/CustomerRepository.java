package com.banking.transactions.customer;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmailAndCustomerIdNot(String email, Long customerId);

    boolean existsByPhoneNumberAndCustomerIdNot(String phoneNumber, Long customerId);
}
