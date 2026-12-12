package com.autoxpress.sales;

import com.autoxpress.sales.SalesModels.PaymentTerms;
import com.autoxpress.sales.SalesModels.SaleItemRequest;
import com.autoxpress.sales.SalesModels.SaleRequest;

import java.math.BigDecimal;

public class SaleRules {
    public static void validate(SaleRequest r) {
        if (r.paymentTerms() == PaymentTerms.CREDIT
                && (r.customerId() == null || r.dueDate() == null || r.dueDate().isBefore(r.saleDate())))
            throw new IllegalArgumentException("Credit requires a customer and due date on or after the sale.");
        if (r.paymentTerms() == PaymentTerms.CASH && r.dueDate() != null)
            throw new IllegalArgumentException("Cash sales have no due date.");
        if (r.items().isEmpty() && r.clinicCharge() == null)
            throw new IllegalArgumentException("Include a product or clinic charge.");
        if (r.items().stream().map(SaleItemRequest::batchId).distinct().count() != r.items().size())
            throw new IllegalArgumentException("Combine repeated batches into one line.");
    }

    public static void payment(SaleRequest r, BigDecimal total) {
        if (r.initialPayment().compareTo(total) > 0)
            throw new IllegalArgumentException("Initial payment exceeds sale total " + total);
        if (r.paymentTerms() == PaymentTerms.CASH && r.initialPayment().compareTo(total) != 0)
            throw new IllegalArgumentException("Cash sale requires full payment of " + total);
    }
}
