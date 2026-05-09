package com.soporte.triage;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/triage")
public class TriageController {

    private final TriageProcessingService triageProcessingService;

    public TriageController(TriageProcessingService triageProcessingService) {
        this.triageProcessingService = triageProcessingService;
    }

    @PostMapping
    public TriageResult createTriage(@Valid @RequestBody TriageRequest request) {
        return triageProcessingService.process(request);
    }

    @GetMapping("/{id}")
    public TriageResult getTriage(@PathVariable("id") String id) {
        return triageProcessingService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Triage no encontrado"));
    }

    @GetMapping("/pending")
    public List<TriageResult> getPendingReviewQueue() {
        return triageProcessingService.getPendingReview();
    }

    @PostMapping("/{id}/reviewed")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void markReviewed(@PathVariable("id") String id) {
        triageProcessingService.markAsReviewed(id);
    }

    @GetMapping("/metrics")
    public TriageMetricsSnapshot getMetrics() {
        return triageProcessingService.getMetrics();
    }
}
