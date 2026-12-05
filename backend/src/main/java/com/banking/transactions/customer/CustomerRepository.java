package com.banking.transactions.customer;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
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
public class CustomerRepository {

    private static final String CUSTOMER_COLUMNS =
            "customer_id, full_name, email, phone_number, created_at, updated_at";

    private static final RowMapper<Customer> CUSTOMER_ROW_MAPPER = (resultSet, rowNumber) ->
            new Customer(
                    resultSet.getLong("customer_id"),
                    resultSet.getString("full_name"),
                    resultSet.getString("email"),
                    resultSet.getString("phone_number"),
                    toLocalDateTime(resultSet.getTimestamp("created_at")),
                    toLocalDateTime(resultSet.getTimestamp("updated_at")));

    private final JdbcTemplate jdbcTemplate;

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Customer> findById(Long customerId) {
        return jdbcTemplate.query(
                        "SELECT " + CUSTOMER_COLUMNS + " FROM customers WHERE customer_id = ?",
                        CUSTOMER_ROW_MAPPER,
                        customerId)
                .stream()
                .findFirst();
    }

    public Page<Customer> findAll(Pageable pageable) {
        String orderBy = buildOrderBy(pageable);
        List<Customer> customers = jdbcTemplate.query(
                "SELECT " + CUSTOMER_COLUMNS + " FROM customers"
                        + orderBy + " LIMIT ? OFFSET ?",
                CUSTOMER_ROW_MAPPER,
                pageable.getPageSize(),
                pageable.getOffset());
        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM customers",
                Long.class);

        return new PageImpl<>(customers, pageable, total == null ? 0 : total);
    }

    public boolean existsByEmail(String email) {
        return exists("SELECT 1 FROM customers WHERE email = ? LIMIT 1", email);
    }

    public boolean existsByPhoneNumber(String phoneNumber) {
        return exists("SELECT 1 FROM customers WHERE phone_number = ? LIMIT 1", phoneNumber);
    }

    public boolean existsByEmailAndCustomerIdNot(String email, Long customerId) {
        return exists(
                "SELECT 1 FROM customers WHERE email = ? AND customer_id <> ? LIMIT 1",
                email,
                customerId);
    }

    public boolean existsByPhoneNumberAndCustomerIdNot(String phoneNumber, Long customerId) {
        return exists(
                "SELECT 1 FROM customers WHERE phone_number = ? AND customer_id <> ? LIMIT 1",
                phoneNumber,
                customerId);
    }

    public Customer insert(Customer customer) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO customers (full_name, email, phone_number) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, customer.getFullName());
            statement.setString(2, customer.getEmail());
            if (customer.getPhoneNumber() == null) {
                statement.setNull(3, Types.VARCHAR);
            } else {
                statement.setString(3, customer.getPhoneNumber());
            }
            return statement;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new DataRetrievalFailureException("Customer insert did not return an ID");
        }
        return findById(generatedId.longValue())
                .orElseThrow(() -> new DataRetrievalFailureException(
                        "Inserted customer could not be retrieved"));
    }

    public Customer update(Customer customer) {
        jdbcTemplate.update(
                "UPDATE customers SET full_name = ?, email = ?, phone_number = ? "
                        + "WHERE customer_id = ?",
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getCustomerId());
        return findById(customer.getCustomerId())
                .orElse(null);
    }

    private boolean exists(String sql, Object... parameters) {
        return !jdbcTemplate.query(sql, (resultSet, rowNumber) -> resultSet.getInt(1), parameters)
                .isEmpty();
    }

    private String buildOrderBy(Pageable pageable) {
        if (pageable.getSort().isUnsorted()) {
            return " ORDER BY customer_id";
        }

        StringBuilder orderBy = new StringBuilder(" ORDER BY ");
        pageable.getSort().forEach(order -> {
            String column = switch (order.getProperty()) {
                case "customerId" -> "customer_id";
                case "fullName" -> "full_name";
                case "email" -> "email";
                case "phoneNumber" -> "phone_number";
                case "createdAt" -> "created_at";
                case "updatedAt" -> "updated_at";
                default -> throw new IllegalArgumentException(
                        "Unsupported customer sort field: " + order.getProperty());
            };
            if (orderBy.length() > " ORDER BY ".length()) {
                orderBy.append(", ");
            }
            orderBy.append(column).append(order.isAscending() ? " ASC" : " DESC");
        });
        return orderBy.toString();
    }

    private static LocalDateTime toLocalDateTime(java.sql.Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
