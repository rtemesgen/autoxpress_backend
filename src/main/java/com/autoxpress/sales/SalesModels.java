package com.autoxpress.sales;

import com.autoxpress.payments.PaymentModels.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Related data types kept together for this feature. */
public final class SalesModels {
    private SalesModels() {}

    public enum PaymentTerms { CASH, CREDIT }

    public record SaleItemRequest(
            @Positive int batchId, @Positive int quantity) {}

    public record ClinicCharge(
            @Positive int jobId,
            @NotNull @DecimalMin("0") @Digits(integer = 12, fraction = 2) BigDecimal amount) {}

    public record SaleRequest(
            @Positive Integer customerId, @NotNull LocalDate saleDate,
            @NotNull PaymentTerms paymentTerms, LocalDate dueDate,
            @NotNull @DecimalMin("0") @Digits(integer = 12, fraction = 2) BigDecimal initialPayment,
            @NotNull PaymentMethod paymentMethod,
            @NotNull @Size(max = 100) List<@NotNull @Valid SaleItemRequest> items,
            @Valid ClinicCharge clinicCharge) {}
}
