package com.autoxpress.payments;

import com.autoxpress.payments.PaymentModels.PaymentRequest;

import com.autoxpress.common.SqlInsert;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class PaymentRepository {
    private final JdbcTemplate jdbc;
    private final SqlInsert insert;
    public PaymentRepository(JdbcTemplate jdbc, SqlInsert insert) { this.jdbc = jdbc; this.insert = insert; }

    public int create(int saleId, PaymentRequest r) {
        return insert.insert("INSERT INTO payment (sale_id, paid_date, amount, method, reference) VALUES (?, ?, ?, ?, ?)",
                saleId, r.paidDate(), r.amount(), r.method().name(), r.reference());
    }
    public List<Map<String, Object>> list(int saleId) {
        return jdbc.queryForList("SELECT * FROM payment WHERE sale_id=? ORDER BY payment_id", saleId);
    }
}
