package com.autoxpress.stock;

import com.autoxpress.stock.StockModels.ReceiveStockRequest;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stock")
public class StockController {
    private final StockRepository stock;
    public StockController(StockRepository stock) { this.stock = stock; }

    @GetMapping
    public List<Map<String, Object>> list() { return stock.list(); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> receive(@Valid @RequestBody ReceiveStockRequest request) {
        return Map.of("id", stock.receive(request));
    }
}
