package com.banking.transactions.account;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {

    private static final String ACCOUNT_COLUMNS =
            "account_id, customer_id, account_number, account_type, status, "
                    + "currency_code, balance, created_at, updated_at";

    private static final RowMapper<Account> ACCOUNT_ROW_MAPPER = (resultSet, rowNumber) ->
            new Account(
                    resultSet.getLong("account_id"),
                    resultSet.getLong("customer_id"),
                    resultSet.getString("account_number"),
                    AccountType.valueOf(resultSet.getString("account_type")),
                    AccountStatus.valueOf(resultSet.getString("status")),
                    resultSet.getString("currency_code"),
                    resultSet.getBigDecimal("balance"),
                    toLocalDateTime(resultSet.getTimestamp("created_at")),
                    toLocalDateTime(resultSet.getTimestamp("updated_at")));

    private final JdbcTemplate jdbcTemplate;

    public AccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Account> findById(Long accountId) {
        return jdbcTemplate.query(
                        "SELECT " + ACCOUNT_COLUMNS + " FROM accounts WHERE account_id = ?",
                        ACCOUNT_ROW_MAPPER,
                        accountId)
                .stream()
                .findFirst();
    }

    public Optional<Account> findByIdForUpdate(Long accountId) {
        return jdbcTemplate.query(
                        "SELECT " + ACCOUNT_COLUMNS
                                + " FROM accounts WHERE account_id = ? FOR UPDATE",
                        ACCOUNT_ROW_MAPPER,
                        accountId)
                .stream()
                .findFirst();
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        return jdbcTemplate.query(
                        "SELECT " + ACCOUNT_COLUMNS + " FROM accounts WHERE account_number = ?",
                        ACCOUNT_ROW_MAPPER,
                        accountNumber)
                .stream()
                .findFirst();
    }

    public boolean existsByAccountNumber(String accountNumber) {
        return !jdbcTemplate.query(
                        "SELECT 1 FROM accounts WHERE account_number = ? LIMIT 1",
                        (resultSet, rowNumber) -> resultSet.getInt(1),
                        accountNumber)
                .isEmpty();
    }

    public Page<Account> findAll(Pageable pageable) {
        String orderBy = buildOrderBy(pageable);
        List<Account> accounts = jdbcTemplate.query(
                "SELECT " + ACCOUNT_COLUMNS + " FROM accounts"
                        + orderBy + " LIMIT ? OFFSET ?",
                ACCOUNT_ROW_MAPPER,
                pageable.getPageSize(),
                pageable.getOffset());
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM accounts", Long.class);

        return new PageImpl<>(accounts, pageable, total == null ? 0 : total);
    }

    public Account insert(Account account) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO accounts "
                            + "(customer_id, account_number, account_type, status, "
                            + "currency_code, balance) VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, account.getCustomerId());
            statement.setString(2, account.getAccountNumber());
            statement.setString(3, account.getAccountType().name());
            statement.setString(4, account.getStatus().name());
            statement.setString(5, account.getCurrencyCode());
            statement.setBigDecimal(6, account.getBalance());
            return statement;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new DataRetrievalFailureException("Account insert did not return an ID");
        }
        return findById(generatedId.longValue())
                .orElseThrow(() -> new DataRetrievalFailureException(
                        "Inserted account could not be retrieved"));
    }

    public int updateBalance(Long accountId, java.math.BigDecimal balance) {
        return jdbcTemplate.update(
                "UPDATE accounts SET balance = ? WHERE account_id = ?",
                balance,
                accountId);
    }

    private String buildOrderBy(Pageable pageable) {
        if (pageable.getSort().isUnsorted()) {
            return " ORDER BY account_id";
        }

        StringBuilder orderBy = new StringBuilder(" ORDER BY ");
        pageable.getSort().forEach(order -> {
            String column = switch (order.getProperty()) {
                case "accountId" -> "account_id";
                case "customerId" -> "customer_id";
                case "accountNumber" -> "account_number";
                case "accountType" -> "account_type";
                case "status" -> "status";
                case "currencyCode" -> "currency_code";
                case "balance" -> "balance";
                case "createdAt" -> "created_at";
                case "updatedAt" -> "updated_at";
                default -> throw new IllegalArgumentException(
                        "Unsupported account sort field: " + order.getProperty());
            };
            if (orderBy.length() > " ORDER BY ".length()) {
                orderBy.append(", ");
            }
            orderBy.append(column).append(order.isAscending() ? " ASC" : " DESC");
        });
        return orderBy.toString();
    }

    private static java.time.LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
