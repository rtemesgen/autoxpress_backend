package com.autoxpress.catalog;

import jakarta.validation.constraints.*;

/** Related data types kept together for this feature. */
public final class CatalogModels {
    private CatalogModels() {}

    public enum CustomerType { INDIVIDUAL, ORGANIZATION }

    public enum ProductCategory { TIRE, SPARE_PART }

    public enum ItemCondition { NEW, USED }

    public record CustomerRequest(
            @NotBlank @Size(max = 120) String name,
            @NotNull CustomerType customerType,
            @Size(max = 30) String phone,
            @Size(max = 255) String address) {}

    public record SupplierRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Size(max = 60) String country,
            @Size(max = 30) String phone) {}

    public record ProductRequest(
            @NotBlank @Size(max = 40) String sku,
            @NotBlank @Size(max = 120) String name,
            @NotNull ProductCategory category,
            @NotNull ItemCondition itemCondition,
            @Size(max = 255) String specifications) {}
}
