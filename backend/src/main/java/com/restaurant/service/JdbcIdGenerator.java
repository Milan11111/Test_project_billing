package com.restaurant.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;
import java.sql.Statement;

/** Executes parameterized inserts and returns generated primary keys safely. */
@Component
public class JdbcIdGenerator {
    private final JdbcTemplate jdbc;
    /** Creates the helper using the configured JDBC template. */
    public JdbcIdGenerator(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /** Inserts a row and returns its generated key from the same database connection. */
    public long insert(String sql, Object... parameters) {
        KeyHolder key = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < parameters.length; i++) statement.setObject(i + 1, parameters[i]);
            return statement;
        }, key);
        Number value = key.getKey();
        if (value == null) throw new IllegalStateException("Insert did not return a generated key");
        return value.longValue();
    }
}
