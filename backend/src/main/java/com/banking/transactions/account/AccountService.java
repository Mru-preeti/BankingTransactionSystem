package com.banking.transactions.account;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Objects;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.banking.transactions.account.dto.AccountResponse;
import com.banking.transactions.account.dto.CreateAccountRequest;
import com.banking.transactions.account.exception.AccountNotFoundException;
import com.banking.transactions.account.exception.AccountNumberGenerationException;
import com.banking.transactions.customer.Customer;
import com.banking.transactions.customer.CustomerRepository;
import com.banking.transactions.customer.exception.CustomerNotFoundException;

@Service
@Transactional(readOnly = true)
public class AccountService {

    private static final String ACCOUNT_NUMBER_CONSTRAINT = "uk_accounts_number";
    private static final long MIN_ACCOUNT_NUMBER = 100_000_000_000_000_000L;
    private static final long MAX_ACCOUNT_NUMBER_EXCLUSIVE = 1_000_000_000_000_000_000L;
    private static final int MAX_ACCOUNT_NUMBER_ATTEMPTS = 5;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionTemplate accountCreationTransaction;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            PlatformTransactionManager transactionManager) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.accountCreationTransaction = new TransactionTemplate(transactionManager);
        this.accountCreationTransaction.setPropagationBehavior(
                TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public AccountResponse createAccount(CreateAccountRequest request) {
        for (int attempt = 0; attempt < MAX_ACCOUNT_NUMBER_ATTEMPTS; attempt++) {
            String accountNumber = generateAccountNumber();
            try {
                return Objects.requireNonNull(accountCreationTransaction.execute(
                        transactionStatus -> createAccountInTransaction(request, accountNumber)));
            } catch (DuplicateKeyException exception) {
                if (!isAccountNumberCollision(exception)) {
                    throw exception;
                }
            }
        }

        throw new AccountNumberGenerationException();
    }

    public AccountResponse getAccountById(Long accountId) {
        return toResponse(findAccount(accountId));
    }

    public Page<AccountResponse> getAllAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable).map(this::toResponse);
    }

    public BigDecimal getAccountBalance(Long accountId) {
        return findAccount(accountId).getBalance();
    }

    private AccountResponse createAccountInTransaction(
            CreateAccountRequest request,
            String accountNumber) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(request.customerId()));

        Account account = new Account(
                customer.getCustomerId(),
                accountNumber,
                request.accountType());
        return toResponse(accountRepository.insert(account));
    }

    private Account findAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    private String generateAccountNumber() {
        return Long.toString(SECURE_RANDOM.nextLong(
                MIN_ACCOUNT_NUMBER,
                MAX_ACCOUNT_NUMBER_EXCLUSIVE));
    }

    private boolean isAccountNumberCollision(DuplicateKeyException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof SQLException sqlException
                    && sqlException.getErrorCode() == 1062) {
                String message = sqlException.getMessage();
                return message != null
                        && message.contains(ACCOUNT_NUMBER_CONSTRAINT);
            }
            cause = cause.getCause();
        }
        return false;
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getAccountId(),
                account.getCustomerId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getStatus(),
                account.getCurrencyCode(),
                account.getBalance(),
                account.getCreatedAt(),
                account.getUpdatedAt());
    }
}
