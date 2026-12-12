package com.autoxpress.clinic;

import com.autoxpress.clinic.ClinicModels.CompleteJobRequest;
import com.autoxpress.clinic.ClinicModels.OpenJobRequest;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clinic/jobs")
public class ClinicController {
    private final ClinicRepository clinic;
    private final ClinicService service;
    public ClinicController(ClinicRepository clinic, ClinicService service) { this.clinic = clinic; this.service = service; }

    @GetMapping
    public List<Map<String, Object>> list() { return clinic.list(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> open(@Valid @RequestBody OpenJobRequest request) { return Map.of("id", clinic.open(request)); }
    @PutMapping("/{id}/completion") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void complete(@PathVariable int id, @Valid @RequestBody CompleteJobRequest request) { service.complete(id, request); }
}
