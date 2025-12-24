package com.jobportal.backend.controller;

import com.jobportal.backend.dto.JobAlertRequest;
import com.jobportal.backend.dto.JobAlertResponse;
import com.jobportal.backend.service.JobAlertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/job-alerts")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class JobAlertController {
    
    private final JobAlertService jobAlertService;
    
    @PostMapping
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<JobAlertResponse> createJobAlert(@Valid @RequestBody JobAlertRequest request) {
        JobAlertResponse response = jobAlertService.createJobAlert(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<List<JobAlertResponse>> getAllJobAlerts() {
        List<JobAlertResponse> alerts = jobAlertService.getAllJobAlertsByUser();
        return ResponseEntity.ok(alerts);
    }
    
    @GetMapping("/active")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<List<JobAlertResponse>> getActiveJobAlerts() {
        List<JobAlertResponse> alerts = jobAlertService.getActiveJobAlertsByUser();
        return ResponseEntity.ok(alerts);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<JobAlertResponse> getJobAlertById(@PathVariable Long id) {
        JobAlertResponse alert = jobAlertService.getJobAlertById(id);
        return ResponseEntity.ok(alert);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<JobAlertResponse> updateJobAlert(
            @PathVariable Long id,
            @Valid @RequestBody JobAlertRequest request) {
        JobAlertResponse response = jobAlertService.updateJobAlert(id, request);
        return ResponseEntity.ok(response);
    }
    
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Void> toggleJobAlertStatus(
            @PathVariable Long id,
            @RequestParam Boolean isActive) {
        jobAlertService.toggleJobAlertStatus(id, isActive);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Void> deleteJobAlert(@PathVariable Long id) {
        jobAlertService.deleteJobAlert(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/trigger")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<List<Map<String, Object>>> triggerJobAlert(@PathVariable Long id) {
        List<Map<String, Object>> matchingJobs = jobAlertService.triggerJobAlert(id);
        return ResponseEntity.ok(matchingJobs);
    }
    
    @GetMapping("/{id}/matches")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<List<Map<String, Object>>> getMatchingJobs(@PathVariable Long id) {
        List<Map<String, Object>> matchingJobs = jobAlertService.getMatchingJobs(id);
        return ResponseEntity.ok(matchingJobs);
    }
}