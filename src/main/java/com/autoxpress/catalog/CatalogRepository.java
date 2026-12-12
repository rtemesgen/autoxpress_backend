package com.autoxpress.catalog;

import com.autoxpress.catalog.CatalogModels.CustomerRequest;
import com.autoxpress.catalog.CatalogModels.ProductRequest;
import com.autoxpress.catalog.CatalogModels.SupplierRequest;

import com.autoxpress.common.SqlInsert;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class CatalogRepository {
    private final JdbcTemplate jdbc;
    private final SqlInsert insert;
    public CatalogRepository(JdbcTemplate jdbc, SqlInsert insert) {
        this.jdbc = jdbc;
        this.insert = insert;
    }

    public List<Map<String, Object>> customers() { return jdbc.queryForList("SELECT * FROM customer ORDER BY customer_id"); }
    public List<Map<String, Object>> suppliers() { return jdbc.queryForList("SELECT * FROM supplier ORDER BY supplier_id"); }
    public List<Map<String, Object>> products() { return jdbc.queryForList("SELECT * FROM product ORDER BY product_id"); }

    public int customer(CustomerRequest r) {
        return insert.insert("INSERT INTO customer (name, customer_type, phone, address) VALUES (?, ?, ?, ?)",
                r.name().trim(), r.customerType().name(), r.phone(), r.address());
    }
    public int supplier(SupplierRequest r) {
        return insert.insert("INSERT INTO supplier (name, country, phone) VALUES (?, ?, ?)",
                r.name().trim(), r.country().trim(), r.phone());
    }
    public int product(ProductRequest r) {
        return insert.insert("INSERT INTO product (sku, name, category, item_condition, specifications) VALUES (?, ?, ?, ?, ?)",
                r.sku().trim(), r.name().trim(), r.category().name(), r.itemCondition().name(), r.specifications());
    }
    public void updateCustomer(int id, CustomerRequest r) {
        found(jdbc.update("UPDATE customer SET name=?, customer_type=?, phone=?, address=? WHERE customer_id=?",
                r.name().trim(), r.customerType().name(), r.phone(), r.address(), id));
    }
    public void updateSupplier(int id, SupplierRequest r) {
        found(jdbc.update("UPDATE supplier SET name=?, country=?, phone=? WHERE supplier_id=?",
                r.name().trim(), r.country().trim(), r.phone(), id));
    }
    public void updateProduct(int id, ProductRequest r) {
        found(jdbc.update("UPDATE product SET sku=?, name=?, category=?, item_condition=?, specifications=? WHERE product_id=?",
                r.sku().trim(), r.name().trim(), r.category().name(), r.itemCondition().name(), r.specifications(), id));
    }
    private void found(int count) {
        if (count == 0) throw new EmptyResultDataAccessException(1);
    }
}
