package com.autoxpress.payments;

import com.autoxpress.payments.PaymentModels.PaymentRequest;

import com.autoxpress.sales.SalesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
    private final SalesRepository sales;
    private final PaymentRepository payments;
    public PaymentService(SalesRepository sales, PaymentRepository payments) { this.sales = sales; this.payments = payments; }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public int pay(int saleId, PaymentRequest request) {
        var saleDate = sales.lock(saleId);
        if (request.paidDate().isBefore(saleDate))
            throw new IllegalArgumentException("Payment cannot predate the sale.");
        if (request.amount().compareTo(sales.balance(saleId)) > 0)
            throw new IllegalArgumentException("Payment exceeds outstanding balance.");
        return payments.create(saleId, request);
    }
}
