package com.autoxpress.payments;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Related data types kept together for this feature. */
public final class PaymentModels {
    private PaymentModels() {}

    public enum PaymentMethod { CASH, MOBILE_MONEY, BANK }

    public record PaymentRequest(
            @NotNull LocalDate paidDate,
            @NotNull @DecimalMin(value = "0", inclusive = false) @Digits(integer = 12, fraction = 2) BigDecimal amount,
            @NotNull PaymentMethod method,
            @Size(max = 100) String reference) {}
}
