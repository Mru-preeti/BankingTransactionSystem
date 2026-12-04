package com.banking.transactions.customer.exception;

public class DuplicateCustomerException extends RuntimeException {

    public DuplicateCustomerException(String fieldName) {
        super("A customer with this " + fieldName + " already exists");
    }
}
