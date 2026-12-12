package com.autoxpress.catalog;

import com.autoxpress.catalog.CatalogModels.CustomerRequest;
import com.autoxpress.catalog.CatalogModels.ProductRequest;
import com.autoxpress.catalog.CatalogModels.SupplierRequest;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogRepository catalog;
    public CatalogController(CatalogRepository catalog) { this.catalog = catalog; }

    @GetMapping("/customers")
    public List<Map<String, Object>> customers() { return catalog.customers(); }
    @PostMapping("/customers") @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> customer(@Valid @RequestBody CustomerRequest request) { return Map.of("id", catalog.customer(request)); }
    @PutMapping("/customers/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void customer(@PathVariable int id, @Valid @RequestBody CustomerRequest request) { catalog.updateCustomer(id, request); }

    @GetMapping("/suppliers")
    public List<Map<String, Object>> suppliers() { return catalog.suppliers(); }
    @PostMapping("/suppliers") @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> supplier(@Valid @RequestBody SupplierRequest request) { return Map.of("id", catalog.supplier(request)); }
    @PutMapping("/suppliers/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supplier(@PathVariable int id, @Valid @RequestBody SupplierRequest request) { catalog.updateSupplier(id, request); }

    @GetMapping("/products")
    public List<Map<String, Object>> products() { return catalog.products(); }
    @PostMapping("/products") @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> product(@Valid @RequestBody ProductRequest request) { return Map.of("id", catalog.product(request)); }
    @PutMapping("/products/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void product(@PathVariable int id, @Valid @RequestBody ProductRequest request) { catalog.updateProduct(id, request); }
}
