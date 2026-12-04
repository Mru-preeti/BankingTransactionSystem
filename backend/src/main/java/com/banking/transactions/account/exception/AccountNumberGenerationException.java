package com.banking.transactions.account.exception;

public class AccountNumberGenerationException extends RuntimeException {

    public AccountNumberGenerationException() {
        super("Could not generate a unique account number after several attempts");
    }
}
