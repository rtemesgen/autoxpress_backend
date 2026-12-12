package com.autoxpress;

import com.autoxpress.payments.PaymentModels.PaymentMethod;
import com.autoxpress.sales.SalesModels.PaymentTerms;
import com.autoxpress.sales.SalesModels.SaleItemRequest;
import com.autoxpress.sales.SalesModels.SaleRequest;

import com.autoxpress.sales.*;
import com.autoxpress.payments.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

abstract class ApiTestSupport {
    static final LocalDate DATE = LocalDate.of(2026, 12, 11);
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired SalesService sales;
    @Autowired PaymentService payments;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> System.getenv("AUTOXPRESS_TEST_DB_URL"));
        registry.add("spring.datasource.username", () -> System.getenv("AUTOXPRESS_DB_USER"));
        registry.add("spring.datasource.password", () -> System.getenv("AUTOXPRESS_DB_PASSWORD"));
    }

    record Fixture(int customer, int supplier, int product, int batch) {}
    Fixture fixture(int quantity) throws Exception {
        int customer = create("/api/customers", """
                {"name":"Demo Customer","customerType":"INDIVIDUAL","phone":"0700000000"}
                """);
        int supplier = create("/api/suppliers", """
                {"name":"Demo Supplier","country":"Japan"}
                """);
        int product = create("/api/products", """
                {"sku":"%s","name":"Demo Tire","category":"TIRE","itemCondition":"NEW","specifications":"205/55 R16"}
                """.formatted(UUID.randomUUID()));
        int batch = create("/api/stock", """
                {"productId":%d,"supplierId":%d,"importReference":"DEMO-TEST","sourceCountry":"Japan",
                 "receivedDate":"2026-12-01","quantity":%d,"unitCost":60,"resalePrice":100}
                """.formatted(product, supplier, quantity));
        return new Fixture(customer, supplier, product, batch);
    }

    int create(String path, Object body) throws Exception {
        String content = body instanceof String text ? text : json.writeValueAsString(body);
        var result = mvc.perform(post(path).contentType("application/json").content(content))
                .andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asInt();
    }

    SaleRequest sale(Fixture f, int quantity, String paid, PaymentTerms terms) {
        return new SaleRequest(f.customer(), DATE, terms, terms == PaymentTerms.CREDIT ? DATE.plusDays(10) : null,
                new BigDecimal(paid), PaymentMethod.CASH, List.of(new SaleItemRequest(f.batch(), quantity)), null);
    }

    int job(Fixture f) throws Exception {
        return create("/api/clinic/jobs", """
                {"customerId":%d,"vehicleRegistration":"DEMO-001","complaint":"Puncture","openedDate":"2026-12-10"}
                """.formatted(f.customer()));
    }

    void complete(int job) throws Exception {
        mvc.perform(put("/api/clinic/jobs/" + job + "/completion").contentType("application/json")
                .content("""
                        {"workDone":"Puncture repaired","completedDate":"2026-12-11"}
                        """)).andExpect(status().isNoContent());
    }

    BigDecimal value(String sql, Object... args) { return jdbc.queryForObject(sql, BigDecimal.class, args); }
}
