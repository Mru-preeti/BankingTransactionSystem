USE banking_system;

CREATE TABLE customers (
    customer_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL,
    phone_number VARCHAR(25) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (customer_id),
    UNIQUE KEY uk_customers_email (email),
    UNIQUE KEY uk_customers_phone (phone_number),
    CONSTRAINT chk_customers_name CHECK (CHAR_LENGTH(TRIM(full_name)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE accounts (
    account_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    customer_id BIGINT UNSIGNED NOT NULL,
    account_number VARCHAR(34) NOT NULL,
    account_type VARCHAR(16) NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    currency_code CHAR(3) NOT NULL DEFAULT 'INR',
    balance DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (account_id),
    UNIQUE KEY uk_accounts_number (account_number),
    KEY idx_accounts_customer_status (customer_id, status),
    CONSTRAINT fk_accounts_customer FOREIGN KEY (customer_id)
        REFERENCES customers (customer_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_accounts_type CHECK (account_type IN ('SAVINGS', 'CHECKING')),
    CONSTRAINT chk_accounts_status CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    CONSTRAINT chk_accounts_balance CHECK (balance >= 0.00)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE transactions (
    transaction_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    transaction_ref VARCHAR(64)
        CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
    transaction_type VARCHAR(16) NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    from_account_id BIGINT UNSIGNED NULL,
    to_account_id BIGINT UNSIGNED NULL,
    from_account_ref VARCHAR(255) NULL,
    to_account_ref VARCHAR(255) NULL,
    amount DECIMAL(19,2) NOT NULL,
    currency_code CHAR(3) NOT NULL DEFAULT 'INR',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    completed_at DATETIME(6) NULL,
    PRIMARY KEY (transaction_id),
    UNIQUE KEY uk_transactions_ref (transaction_ref),
    KEY idx_transactions_from_history (from_account_id, created_at, transaction_id),
    KEY idx_transactions_to_history (to_account_id, created_at, transaction_id),
    KEY idx_transactions_status_created (status, created_at),
    KEY idx_transactions_type_created (transaction_type, created_at),
    CONSTRAINT fk_transactions_from_account FOREIGN KEY (from_account_id)
        REFERENCES accounts (account_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_transactions_to_account FOREIGN KEY (to_account_id)
        REFERENCES accounts (account_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_transactions_type CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),
    CONSTRAINT chk_transactions_status
        CHECK (status IN ('PENDING', 'SUCCEEDED', 'FAILED', 'REJECTED')),
    CONSTRAINT chk_transactions_amount
        CHECK (status IN ('FAILED', 'REJECTED') OR amount > 0.00),
    CONSTRAINT chk_transactions_account_shape CHECK (
        status IN ('FAILED', 'REJECTED')
        OR (transaction_type = 'DEPOSIT' AND from_account_id IS NULL AND to_account_id IS NOT NULL)
        OR (transaction_type = 'WITHDRAWAL' AND from_account_id IS NOT NULL AND to_account_id IS NULL)
        OR (transaction_type = 'TRANSFER' AND from_account_id IS NOT NULL
            AND to_account_id IS NOT NULL AND from_account_id <> to_account_id)
    ),
    CONSTRAINT chk_transactions_completion CHECK (
        (status = 'PENDING' AND completed_at IS NULL)
        OR (status IN ('SUCCEEDED', 'FAILED', 'REJECTED') AND completed_at IS NOT NULL)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE transaction_audit (
    audit_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    transaction_id BIGINT UNSIGNED NOT NULL,
    account_id BIGINT UNSIGNED NULL,
    event_type VARCHAR(32) NOT NULL,
    previous_status VARCHAR(16) NULL,
    new_status VARCHAR(16) NULL,
    balance_before DECIMAL(19,2) NULL,
    balance_after DECIMAL(19,2) NULL,
    details VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (audit_id),
    KEY idx_audit_transaction_time (transaction_id, created_at),
    KEY idx_audit_account_time (account_id, created_at),
    CONSTRAINT fk_audit_transaction FOREIGN KEY (transaction_id)
        REFERENCES transactions (transaction_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_audit_account FOREIGN KEY (account_id)
        REFERENCES accounts (account_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_audit_previous_status CHECK (previous_status IS NULL
        OR previous_status IN ('PENDING', 'SUCCEEDED', 'FAILED', 'REJECTED')),
    CONSTRAINT chk_audit_new_status CHECK (new_status IS NULL
        OR new_status IN ('PENDING', 'SUCCEEDED', 'FAILED', 'REJECTED')),
    CONSTRAINT chk_audit_balance_pair CHECK (
        (balance_before IS NULL AND balance_after IS NULL)
        OR (balance_before IS NOT NULL AND balance_after IS NOT NULL
            AND balance_before >= 0.00 AND balance_after >= 0.00)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE failed_transactions (
    failure_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    transaction_id BIGINT UNSIGNED NOT NULL,
    failure_code VARCHAR(50) NOT NULL,
    failure_reason VARCHAR(500) NOT NULL,
    failed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (failure_id),
    UNIQUE KEY uk_failed_transactions_transaction (transaction_id),
    KEY idx_failed_transactions_code_time (failure_code, failed_at),
    CONSTRAINT fk_failed_transactions_transaction FOREIGN KEY (transaction_id)
        REFERENCES transactions (transaction_id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_failure_reason CHECK (CHAR_LENGTH(TRIM(failure_reason)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
