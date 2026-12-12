package com.autoxpress;

import com.autoxpress.sales.SalesModels.PaymentTerms;
import com.autoxpress.sales.SalesModels.SaleItemRequest;
import com.autoxpress.sales.SalesModels.SaleRequest;

import com.autoxpress.sales.*;
import com.autoxpress.payments.PaymentModels.PaymentMethod;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SaleRulesTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 11);
    private SaleRequest request(Integer customer, PaymentTerms terms, LocalDate due, String paid, List<SaleItemRequest> items) {
        return new SaleRequest(customer, DATE, terms, due, new BigDecimal(paid), PaymentMethod.CASH, items, null);
    }

    @Test void creditRequiresCustomerAndDueDate() {
        assertThrows(IllegalArgumentException.class, () -> SaleRules.validate(request(null, PaymentTerms.CREDIT, DATE, "0", List.of(new SaleItemRequest(1, 1)))));
        assertThrows(IllegalArgumentException.class, () -> SaleRules.validate(request(1, PaymentTerms.CREDIT, null, "0", List.of(new SaleItemRequest(1, 1)))));
        assertThrows(IllegalArgumentException.class, () -> SaleRules.validate(request(1, PaymentTerms.CREDIT, DATE.minusDays(1), "0", List.of(new SaleItemRequest(1, 1)))));
    }

    @Test void emptyAndDuplicateLinesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> SaleRules.validate(request(1, PaymentTerms.CREDIT, DATE, "0", List.of())));
        assertThrows(IllegalArgumentException.class, () -> SaleRules.validate(request(1, PaymentTerms.CREDIT, DATE, "0", List.of(new SaleItemRequest(1, 1), new SaleItemRequest(1, 2)))));
    }

    @Test void cashMustBeFullyPaid() {
        var r = request(null, PaymentTerms.CASH, null, "100", List.of(new SaleItemRequest(1, 1)));
        assertDoesNotThrow(() -> SaleRules.validate(r));
        assertDoesNotThrow(() -> SaleRules.payment(r, new BigDecimal("100")));
        assertThrows(IllegalArgumentException.class, () -> SaleRules.payment(r, new BigDecimal("101")));
        assertThrows(IllegalArgumentException.class, () -> SaleRules.payment(r, new BigDecimal("99")));
    }

    @Test void cashCannotHaveDueDate() {
        assertThrows(IllegalArgumentException.class, () -> SaleRules.validate(request(null, PaymentTerms.CASH, DATE, "100", List.of(new SaleItemRequest(1, 1)))));
    }

    @Test void beanValidationChecksNestedItemsAndMoney() {
        try (var factory = jakarta.validation.Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertFalse(validator.validate(request(1, PaymentTerms.CREDIT, DATE, "1.001", List.of(new SaleItemRequest(1, 1)))).isEmpty());
            assertFalse(validator.validate(request(1, PaymentTerms.CREDIT, DATE, "0", List.of(new SaleItemRequest(1, 0)))).isEmpty());
        }
    }
}
