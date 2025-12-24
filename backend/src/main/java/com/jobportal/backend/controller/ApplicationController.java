package com.jobportal.backend.controller;

import com.jobportal.backend.enums.ApplicationStatus;
import com.jobportal.backend.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ApplicationController {
    
    private final ApplicationService applicationService;
    
    @PostMapping
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Map<String, Object>> applyForJob(@RequestBody Map<String, Object> applicationData) {
        Map<String, Object> response = applicationService.applyForJob(applicationData);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<List<Map<String, Object>>> getMyApplications() {
        List<Map<String, Object>> applications = applicationService.getApplicationsByCurrentUser();
        return ResponseEntity.ok(applications);
    }
    
    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getApplicationsByJob(@PathVariable Long jobId) {
        List<Map<String, Object>> applications = applicationService.getApplicationsByJob(jobId);
        return ResponseEntity.ok(applications);
    }
    
    @GetMapping("/employer")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<List<Map<String, Object>>> getEmployerApplications() {
        List<Map<String, Object>> applications = applicationService.getApplicationsForCurrentEmployer();
        return ResponseEntity.ok(applications);
    }
    
    @PatchMapping("/{applicationId}/status")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public ResponseEntity<Void> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam ApplicationStatus status) {
        applicationService.updateApplicationStatus(applicationId, status);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{applicationId}/cv/download")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Resource> downloadApplicationCv(@PathVariable Long applicationId) {
        try {
            Map<String, Object> downloadInfo = applicationService.downloadApplicationCv(applicationId);
            Resource resource = (Resource) downloadInfo.get("resource");
            String contentType = (String) downloadInfo.get("contentType");
            String filename = (String) downloadInfo.get("filename");

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('JOB_SEEKER', 'EMPLOYER', 'ADMIN')")
    public ResponseEntity<Map<String, Long>> getApplicationStats() {
        Map<String, Long> stats = applicationService.getApplicationStats();
        return ResponseEntity.ok(stats);
    }
    
    @DeleteMapping("/{applicationId}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Void> withdrawApplication(@PathVariable Long applicationId) {
        applicationService.withdrawApplication(applicationId);
        return ResponseEntity.ok().build();
    }
}