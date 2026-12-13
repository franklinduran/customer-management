package com.oriontek.customers.customer.query;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
class CustomerReadRepository {

    private static final String CUSTOMER_COLUMNS = "id, name, email, phone, created_at, updated_at";
    private static final String ADDRESS_COLUMNS = "id, customer_id, label, street, city, state, postal_code, country";
    private static final String SEARCH_FILTER = """
             where lower(name) like :pattern escape '\\'
                or email like :pattern escape '\\'
                or phone like :pattern escape '\\'
            """;

    private final JdbcClient jdbc;

    CustomerReadRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Optional<CustomerView> findById(Long customerId) {
        return jdbc.sql("select " + CUSTOMER_COLUMNS + " from customers where id = :id")
                .param("id", customerId)
                .query((rs, rowNum) -> mapCustomer(rs))
                .optional()
                .map(customer -> withAddresses(List.of(customer)).getFirst());
    }

    List<CustomerView> findPage(String search, int offset, int limit) {
        String sql = "select " + CUSTOMER_COLUMNS + " from customers"
                + (search == null ? "" : SEARCH_FILTER)
                + " order by lower(name), id offset :offset rows fetch next :limit rows only";
        var statement = jdbc.sql(sql).param("offset", offset).param("limit", limit);
        if (search != null) {
            statement = statement.param("pattern", likePattern(search));
        }
        return withAddresses(statement.query((rs, rowNum) -> mapCustomer(rs)).list());
    }

    long count(String search) {
        var statement = jdbc.sql("select count(*) from customers" + (search == null ? "" : SEARCH_FILTER));
        if (search != null) {
            statement = statement.param("pattern", likePattern(search));
        }
        return statement.query(Long.class).single();
    }

    boolean exists(Long customerId) {
        return jdbc.sql("select count(*) from customers where id = :id")
                .param("id", customerId)
                .query(Long.class)
                .single() > 0;
    }

    Optional<AddressView> findAddress(Long customerId, Long addressId) {
        return jdbc.sql("select " + ADDRESS_COLUMNS + " from addresses where id = :id and customer_id = :customerId")
                .param("id", addressId)
                .param("customerId", customerId)
                .query((rs, rowNum) -> mapAddress(rs))
                .optional();
    }

    private List<CustomerView> withAddresses(List<CustomerView> customers) {
        if (customers.isEmpty()) {
            return customers;
        }
        Map<Long, List<AddressView>> byCustomer =
                findAddressesByCustomer(customers.stream().map(CustomerView::id).toList());
        return customers.stream()
                .map(customer -> customer.withAddresses(byCustomer.getOrDefault(customer.id(), List.of())))
                .toList();
    }

    private Map<Long, List<AddressView>> findAddressesByCustomer(Collection<Long> customerIds) {
        return jdbc.sql("select " + ADDRESS_COLUMNS + " from addresses where customer_id in (:ids) order by id")
                .param("ids", customerIds)
                .query((rs, rowNum) -> Map.entry(rs.getLong("customer_id"), mapAddress(rs)))
                .list()
                .stream()
                .collect(Collectors.groupingBy(Map.Entry::getKey, LinkedHashMap::new,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())));
    }

    private static CustomerView mapCustomer(ResultSet rs) throws SQLException {
        return new CustomerView(rs.getLong("id"), rs.getString("name"), rs.getString("email"), rs.getString("phone"),
                toInstant(rs, "created_at"), toInstant(rs, "updated_at"), List.of());
    }

    private static AddressView mapAddress(ResultSet rs) throws SQLException {
        return new AddressView(rs.getLong("id"), rs.getString("label"), rs.getString("street"), rs.getString("city"),
                rs.getString("state"), rs.getString("postal_code"), rs.getString("country"));
    }

    private static Instant toInstant(ResultSet rs, String column) throws SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }

    private static String likePattern(String search) {
        String escaped = search.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
