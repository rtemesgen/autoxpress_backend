package com.autoxpress.stock;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Related data types kept together for this feature. */
public final class StockModels {
    private StockModels() {}

    public record ReceiveStockRequest(
            @Positive int productId, @Positive int supplierId,
            @NotBlank @Size(max = 80) String importReference,
            @NotBlank @Size(max = 60) String sourceCountry,
            @NotNull LocalDate receivedDate, @Positive int quantity,
            @NotNull @DecimalMin("0") @Digits(integer = 12, fraction = 2) BigDecimal unitCost,
            @NotNull @DecimalMin("0") @Digits(integer = 12, fraction = 2) BigDecimal resalePrice) {}

    public record Batch(int id, BigDecimal price, LocalDate receivedDate) {}
}
