package com.autoxpress.sales;

import com.autoxpress.sales.SalesModels.SaleRequest;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sales")
public class SalesController {
    private final SalesService service;
    private final SalesRepository sales;
    public SalesController(SalesService service, SalesRepository sales) { this.service = service; this.sales = sales; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> sell(@Valid @RequestBody SaleRequest request) { return Map.of("id", service.sell(request)); }
    @GetMapping
    public List<Map<String, Object>> list() { return sales.list(); }
    @GetMapping("/{id}")
    public Map<String, Object> find(@PathVariable int id) { return sales.find(id); }
    @GetMapping("/{id}/items")
    public List<Map<String, Object>> items(@PathVariable int id) {
        sales.find(id);
        return sales.items(id);
    }
}
