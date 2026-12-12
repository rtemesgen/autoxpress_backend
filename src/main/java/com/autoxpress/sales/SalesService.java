package com.autoxpress.sales;

import com.autoxpress.clinic.ClinicModels.JobStatus;
import com.autoxpress.payments.PaymentModels.PaymentRequest;
import com.autoxpress.sales.SalesModels.SaleItemRequest;
import com.autoxpress.sales.SalesModels.SaleRequest;

import com.autoxpress.clinic.*;
import com.autoxpress.payments.*;
import com.autoxpress.stock.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Comparator;

@Service
public class SalesService {
    private final SalesRepository sales;
    private final StockRepository stock;
    private final ClinicRepository clinic;
    private final PaymentRepository payments;

    public SalesService(SalesRepository sales, StockRepository stock, ClinicRepository clinic, PaymentRepository payments) {
        this.sales = sales; this.stock = stock; this.clinic = clinic; this.payments = payments;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public int sell(SaleRequest request) {
        SaleRules.validate(request);
        int id = sales.create(request);
        BigDecimal total = BigDecimal.ZERO;
        // Every writer locks batches in ascending order to reduce deadlocks.
        for (var item : request.items().stream().sorted(Comparator.comparingInt(SaleItemRequest::batchId)).toList()) {
            var batch = stock.lock(item.batchId());
            if (request.saleDate().isBefore(batch.receivedDate()))
                throw new IllegalArgumentException("Sale cannot predate the stock receipt.");
            if (stock.available(item.batchId()) < item.quantity())
                throw new IllegalArgumentException("Insufficient stock for batch " + item.batchId());
            sales.productLine(id, item, stock.description(item.batchId()), batch.price());
            total = total.add(batch.price().multiply(BigDecimal.valueOf(item.quantity())));
        }
        if (request.clinicCharge() != null) {
            var charge = request.clinicCharge();
            var job = clinic.lock(charge.jobId());
            if (request.customerId() == null || request.customerId() != job.customerId())
                throw new IllegalArgumentException("Sale customer must match clinic customer.");
            if (job.status() != JobStatus.COMPLETED)
                throw new IllegalArgumentException("Complete the clinic job before billing.");
            if (request.saleDate().isBefore(job.completedDate()))
                throw new IllegalArgumentException("Sale cannot predate clinic completion.");
            if (clinic.billed(job.id())) throw new IllegalArgumentException("Clinic job is already billed.");
            sales.clinicLine(id, charge);
            total = total.add(charge.amount());
        }
        SaleRules.payment(request, total);
        if (request.initialPayment().signum() > 0)
            payments.create(id, new PaymentRequest(request.saleDate(), request.initialPayment(), request.paymentMethod(), null));
        return id;
    }
}
