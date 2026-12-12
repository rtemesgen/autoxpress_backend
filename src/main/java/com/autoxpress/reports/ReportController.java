package com.autoxpress.reports;

import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportRepository reports;
    public ReportController(ReportRepository reports) { this.reports = reports; }

    @GetMapping("/debtors")
    public List<Map<String, Object>> debtors() { return reports.debtors(); }
    @GetMapping("/sales")
    public List<Map<String, Object>> sales(@RequestParam LocalDate from, @RequestParam LocalDate to) { return reports.sales(from, to); }
    @GetMapping("/collections")
    public List<Map<String, Object>> collections(@RequestParam LocalDate from, @RequestParam LocalDate to) { return reports.collections(from, to); }
    @GetMapping("/clinic")
    public List<Map<String, Object>> clinic() { return reports.clinic(); }
}
