package com.jobtracker.controller;

import com.jobtracker.dto.request.JobApplicationRequest;
import com.jobtracker.dto.response.DashboardSummaryResponse;
import com.jobtracker.dto.response.JobApplicationResponse;
import com.jobtracker.entity.ApplicationStatus;
import com.jobtracker.service.JobApplicationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/applications")
public class JobApplicationController {

    private final JobApplicationService service;

    public JobApplicationController(JobApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<JobApplicationResponse>> list(
            Authentication auth,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "updatedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Sort sort = "asc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        PageRequest pageable = PageRequest.of(page, Math.min(size, 100), sort);
        return ResponseEntity.ok(service.list(auth.getName(), status, search, pageable));
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> summary(Authentication auth) {
        return ResponseEntity.ok(service.getSummary(auth.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> getById(Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(service.getById(auth.getName(), id));
    }

    @PostMapping
    public ResponseEntity<JobApplicationResponse> create(
            Authentication auth,
            @Valid @RequestBody JobApplicationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(auth.getName(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> update(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody JobApplicationRequest request
    ) {
        return ResponseEntity.ok(service.update(auth.getName(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        service.delete(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
