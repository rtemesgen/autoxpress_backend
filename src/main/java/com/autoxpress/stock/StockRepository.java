package com.autoxpress.stock;

import com.autoxpress.stock.StockModels.Batch;
import com.autoxpress.stock.StockModels.ReceiveStockRequest;

import com.autoxpress.common.SqlInsert;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class StockRepository {
    private final JdbcTemplate jdbc;
    private final SqlInsert insert;
    public StockRepository(JdbcTemplate jdbc, SqlInsert insert) { this.jdbc = jdbc; this.insert = insert; }

    public List<Map<String, Object>> list() { return jdbc.queryForList("SELECT * FROM stock_available ORDER BY batch_id"); }

    public int receive(ReceiveStockRequest r) {
        return insert.insert("""
                INSERT INTO stock_batch (product_id, supplier_id, import_reference, source_country,
                    received_date, quantity_received, unit_cost, resale_price) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """, r.productId(), r.supplierId(), r.importReference().trim(), r.sourceCountry().trim(),
                r.receivedDate(), r.quantity(), r.unitCost(), r.resalePrice());
    }

    public Batch lock(int id) {
        return jdbc.queryForObject("SELECT batch_id, resale_price, received_date FROM stock_batch WHERE batch_id=? FOR UPDATE",
                (rs, row) -> new Batch(rs.getInt(1), rs.getBigDecimal(2), rs.getDate(3).toLocalDate()), id);
    }
    public long available(int id) {
        return jdbc.queryForObject("SELECT quantity_available FROM stock_available WHERE batch_id=?", Long.class, id);
    }
    public String description(int id) {
        return jdbc.queryForObject("SELECT name FROM stock_available WHERE batch_id=?", String.class, id);
    }
}
