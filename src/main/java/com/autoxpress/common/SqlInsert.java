package com.autoxpress.common;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Component;
import java.sql.Statement;

/** Only the repeated generated-ID plumbing; SQL stays in the repositories. */
@Component
public class SqlInsert {
    private final JdbcTemplate jdbc;

    public SqlInsert(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public int insert(String sql, Object... values) {
        var keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            try {
                for (int i = 0; i < values.length; i++) statement.setObject(i + 1, values[i]);
                return statement;
            } catch (java.sql.SQLException error) {
                statement.close();
                throw error;
            }
        }, keys);
        Number key = keys.getKey();
        if (key == null) throw new IllegalStateException("No generated ID returned");
        return key.intValue();
    }
}
