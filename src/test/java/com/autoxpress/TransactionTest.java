package com.autoxpress;

import com.autoxpress.payments.PaymentModels.PaymentMethod;
import com.autoxpress.payments.PaymentModels.PaymentRequest;
import com.autoxpress.sales.SalesModels.ClinicCharge;
import com.autoxpress.sales.SalesModels.PaymentTerms;
import com.autoxpress.sales.SalesModels.SaleItemRequest;
import com.autoxpress.sales.SalesModels.SaleRequest;

import com.autoxpress.sales.*;
import com.autoxpress.payments.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "AUTOXPRESS_TEST_DB_URL", matches = ".+")
class TransactionTest extends ApiTestSupport {
    @Test void failedSecondLineRollsBackTheWholeSale() throws Exception {
        var first = fixture(5);
        var second = fixture(1);
        var request = new SaleRequest(first.customer(), DATE, PaymentTerms.CREDIT, DATE, BigDecimal.ZERO,
                PaymentMethod.BANK, List.of(new SaleItemRequest(first.batch(), 2), new SaleItemRequest(second.batch(), 2)), null);
        var count = value("SELECT COUNT(*) FROM sale");
        mvc.perform(post("/api/sales").contentType("application/json").content(json.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        assertEquals(count, value("SELECT COUNT(*) FROM sale"));
        assertEquals(0, value("SELECT quantity_available FROM stock_available WHERE batch_id=?", first.batch()).compareTo(new BigDecimal("5")));
        var missing = new SaleRequest(first.customer(), DATE, PaymentTerms.CREDIT, DATE, BigDecimal.ZERO,
                PaymentMethod.BANK, List.of(new SaleItemRequest(first.batch(), 2), new SaleItemRequest(Integer.MAX_VALUE, 1)), null);
        mvc.perform(post("/api/sales").contentType("application/json").content(json.writeValueAsString(missing)))
                .andExpect(status().isNotFound());
        assertEquals(count, value("SELECT COUNT(*) FROM sale"));
    }

    @Test void cashAndPaymentRulesRejectBadAmountsWithoutChangingRecords() throws Exception {
        var f = fixture(5);
        var count = value("SELECT COUNT(*) FROM sale");
        mvc.perform(post("/api/sales").contentType("application/json").content(json.writeValueAsString(sale(f, 1, "99", PaymentTerms.CASH))))
                .andExpect(status().isBadRequest());
        assertEquals(count, value("SELECT COUNT(*) FROM sale"));
        int id = create("/api/sales", sale(f, 1, "0", PaymentTerms.CREDIT));
        for (String amount : List.of("101", "0", "-1", "1.001", "1000000000000")) {
            mvc.perform(post("/api/sales/" + id + "/payments").contentType("application/json")
                    .content("{\"paidDate\":\"2026-12-11\",\"amount\":" + amount + ",\"method\":\"BANK\"}"))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(post("/api/sales/" + id + "/payments").contentType("application/json")
                .content("{\"paidDate\":\"2026-12-10\",\"amount\":1,\"method\":\"BANK\"}"))
                .andExpect(status().isBadRequest());
        assertEquals(0, value("SELECT balance FROM sale_balance WHERE sale_id=?", id).compareTo(new BigDecimal("100")));
        create("/api/sales/" + id + "/payments", new PaymentRequest(DATE, new BigDecimal("100"), PaymentMethod.BANK, null));
        assertEquals(0, value("SELECT balance FROM sale_balance WHERE sale_id=?", id).signum());
    }

    @Test void concurrentSalesCannotSellTheLastItemTwice() throws Exception {
        var f = fixture(1);
        race(() -> sales.sell(sale(f, 1, "100", PaymentTerms.CASH)));
        assertEquals(0, value("SELECT quantity_available FROM stock_available WHERE batch_id=?", f.batch()).signum());
    }

    @Test void concurrentPaymentsCannotOverpay() throws Exception {
        var f = fixture(1);
        int id = create("/api/sales", sale(f, 1, "0", PaymentTerms.CREDIT));
        race(() -> payments.pay(id, new PaymentRequest(DATE, new BigDecimal("100"), PaymentMethod.BANK, null)));
        assertEquals(0, value("SELECT balance FROM sale_balance WHERE sale_id=?", id).signum());
        assertEquals(0, value("SELECT COUNT(*) FROM payment WHERE sale_id=?", id).compareTo(BigDecimal.ONE));
    }

    @Test void concurrentClinicBillingCreatesOnlyOneBill() throws Exception {
        var f = fixture(1);
        int job = job(f);
        complete(job);
        var request = new SaleRequest(f.customer(), DATE, PaymentTerms.CASH, null, new BigDecimal("25"),
                PaymentMethod.CASH, List.of(), new ClinicCharge(job, new BigDecimal("25")));
        race(() -> sales.sell(request));
        assertEquals(0, value("SELECT COUNT(*) FROM sale_item WHERE job_id=?", job).compareTo(BigDecimal.ONE));
    }

    private void race(Callable<Integer> action) throws Exception {
        var start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<Boolean> attempt = () -> {
                start.await();
                try { action.call(); return true; }
                catch (IllegalArgumentException expected) { return false; }
            };
            var first = pool.submit(attempt);
            var second = pool.submit(attempt);
            start.countDown();
            assertNotEquals(first.get(20, TimeUnit.SECONDS), second.get(20, TimeUnit.SECONDS), "Exactly one operation must succeed");
        }
    }
}
