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
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "AUTOXPRESS_TEST_DB_URL", matches = ".+")
class DemoFlowTest extends ApiTestSupport {
    @Test void registrationStockCreditPaymentsAndClinicWorkTogether() throws Exception {
        var f = fixture(10);
        int saleId = create("/api/sales", sale(f, 2, "50", PaymentTerms.CREDIT));
        create("/api/sales/" + saleId + "/payments", new PaymentRequest(DATE, new BigDecimal("100"), PaymentMethod.BANK, "DEMO-REF"));
        mvc.perform(get("/api/sales/" + saleId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(200)).andExpect(jsonPath("$.paid").value(150))
                .andExpect(jsonPath("$.balance").value(50));
        assertEquals(0, value("SELECT quantity_available FROM stock_available WHERE batch_id=?", f.batch()).compareTo(new BigDecimal("8")));
        int job = job(f);
        complete(job);
        var mixed = new SaleRequest(f.customer(), DATE, PaymentTerms.CASH, null, new BigDecimal("125"),
                PaymentMethod.CASH, List.of(new SaleItemRequest(f.batch(), 1)), new ClinicCharge(job, new BigDecimal("25")));
        int bill = create("/api/sales", mixed);
        mvc.perform(get("/api/sales/" + bill + "/items")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/sales/" + bill)).andExpect(jsonPath("$.balance").value(0));
        mvc.perform(get("/api/sales/" + saleId + "/payments")).andExpect(jsonPath("$.length()").value(2));
        for (String path : List.of("/api/customers", "/api/suppliers", "/api/products", "/api/stock", "/api/sales",
                "/api/clinic/jobs", "/api/reports/debtors", "/api/reports/clinic",
                "/api/reports/sales?from=2026-12-01&to=2026-12-31",
                "/api/reports/collections?from=2026-12-01&to=2026-12-31")) {
            mvc.perform(get(path)).andExpect(status().isOk());
        }
        mvc.perform(post("/api/sales").contentType("application/json").content(json.writeValueAsString(mixed)))
                .andExpect(status().isBadRequest());
        assertEquals(0, value("SELECT quantity_available FROM stock_available WHERE batch_id=?", f.batch()).compareTo(new BigDecimal("7")));
    }

    @Test void catalogUpdatesAndDuplicateSkus() throws Exception {
        var f = fixture(1);
        mvc.perform(put("/api/customers/" + f.customer()).contentType("application/json")
                .content("""
                        {"name":"Updated","customerType":"ORGANIZATION","address":"Kisenyi"}
                        """)).andExpect(status().isNoContent());
        mvc.perform(put("/api/suppliers/" + f.supplier()).contentType("application/json")
                .content("""
                        {"name":"Updated supplier","country":"Germany"}
                        """)).andExpect(status().isNoContent());
        String sku = "EDIT-" + f.product();
        String product = """
                {"sku":"%s","name":"Used tire","category":"TIRE","itemCondition":"USED"}
                """.formatted(sku);
        mvc.perform(put("/api/products/" + f.product()).contentType("application/json").content(product))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/products").contentType("application/json").content(product))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/products/2147483647").contentType("application/json").content(product))
                .andExpect(status().isNotFound());
    }

    @Test void malformedInputAndMissingRecordsHaveReadableHttpErrors() throws Exception {
        mvc.perform(post("/api/products").contentType("application/json")
                .content("""
                        {"sku":"x","name":"x","category":"UNKNOWN","itemCondition":"NEW"}
                        """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").exists());
        mvc.perform(post("/api/customers").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/sales").contentType("application/json").content("{"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/sales/2147483647")).andExpect(status().isNotFound());
        mvc.perform(get("/api/reports/sales?from=bad&to=2026-12-31")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/reports/sales?from=2026-12-31&to=2026-12-01")).andExpect(status().isBadRequest());
    }

    @Test void clinicRequiresCompletionMatchingCustomerAndValidDates() throws Exception {
        var f = fixture(1);
        int job = job(f);
        var request = new SaleRequest(f.customer(), DATE, PaymentTerms.CASH, null, new BigDecimal("25"),
                PaymentMethod.CASH, List.of(), new ClinicCharge(job, new BigDecimal("25")));
        mvc.perform(post("/api/sales").contentType("application/json").content(json.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/clinic/jobs/" + job + "/completion").contentType("application/json")
                .content("""
                        {"workDone":"Repaired","completedDate":"2026-12-01"}
                        """)).andExpect(status().isBadRequest());
        complete(job);
        var wrong = new SaleRequest(null, DATE, PaymentTerms.CASH, null, new BigDecimal("25"),
                PaymentMethod.CASH, List.of(), request.clinicCharge());
        mvc.perform(post("/api/sales").contentType("application/json").content(json.writeValueAsString(wrong)))
                .andExpect(status().isBadRequest());
        create("/api/sales", request);
        mvc.perform(put("/api/clinic/jobs/" + job + "/completion").contentType("application/json")
                .content("""
                        {"workDone":"Changed","completedDate":"2026-12-12"}
                        """)).andExpect(status().isBadRequest());
    }
}
