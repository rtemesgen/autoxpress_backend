package com.autoxpress.payments;

import com.autoxpress.payments.PaymentModels.PaymentRequest;

import com.autoxpress.sales.SalesRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sales/{saleId}/payments")
public class PaymentController {
    private final PaymentService service;
    private final PaymentRepository payments;
    private final SalesRepository sales;
    public PaymentController(PaymentService service, PaymentRepository payments, SalesRepository sales) {
        this.service = service; this.payments = payments; this.sales = sales;
    }
    @GetMapping
    public List<Map<String, Object>> list(@PathVariable int saleId) {
        sales.find(saleId);
        return payments.list(saleId);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> pay(@PathVariable int saleId, @Valid @RequestBody PaymentRequest request) {
        return Map.of("id", service.pay(saleId, request));
    }
}
