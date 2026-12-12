package com.autoxpress.sales;

import com.autoxpress.sales.SalesModels.ClinicCharge;
import com.autoxpress.sales.SalesModels.SaleItemRequest;
import com.autoxpress.sales.SalesModels.SaleRequest;

import com.autoxpress.common.SqlInsert;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public class SalesRepository {
    private final JdbcTemplate jdbc;
    private final SqlInsert insert;
    public SalesRepository(JdbcTemplate jdbc, SqlInsert insert) { this.jdbc = jdbc; this.insert = insert; }

    public int create(SaleRequest r) {
        return insert.insert("INSERT INTO sale (customer_id, sale_date, payment_terms, due_date) VALUES (?, ?, ?, ?)",
                r.customerId(), r.saleDate(), r.paymentTerms().name(), r.dueDate());
    }
    public void productLine(int saleId, SaleItemRequest item, String description, BigDecimal price) {
        insert.insert("INSERT INTO sale_item (sale_id, batch_id, description, quantity, unit_price) VALUES (?, ?, ?, ?, ?)",
                saleId, item.batchId(), description, item.quantity(), price);
    }
    public void clinicLine(int saleId, ClinicCharge charge) {
        insert.insert("INSERT INTO sale_item (sale_id, job_id, description, quantity, unit_price) VALUES (?, ?, ?, 1, ?)",
                saleId, charge.jobId(), "Tire clinic job " + charge.jobId(), charge.amount());
    }
    public LocalDate lock(int id) {
        return jdbc.queryForObject("SELECT sale_date FROM sale WHERE sale_id=? FOR UPDATE",
                (rs, row) -> rs.getDate(1).toLocalDate(), id);
    }
    public BigDecimal balance(int id) {
        return jdbc.queryForObject("SELECT balance FROM sale_balance WHERE sale_id=?", BigDecimal.class, id);
    }
    public List<Map<String, Object>> list() { return jdbc.queryForList("SELECT * FROM sale_balance ORDER BY sale_id"); }
    public Map<String, Object> find(int id) {
        return jdbc.queryForMap("SELECT * FROM sale_balance WHERE sale_id=?", id);
    }
    public List<Map<String, Object>> items(int id) {
        return jdbc.queryForList("SELECT * FROM sale_item WHERE sale_id=? ORDER BY sale_item_id", id);
    }
}
