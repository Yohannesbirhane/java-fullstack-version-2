package com.jobportal.backend.controller;

import com.jobportal.backend.dto.CvTemplateRequest;
import com.jobportal.backend.dto.CvTemplateResponse;
import com.jobportal.backend.service.CvTemplateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cv-templates")
@RequiredArgsConstructor
public class CvTemplateController {
    
    private final CvTemplateService cvTemplateService;
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CvTemplateResponse> createTemplate(@Valid @RequestBody CvTemplateRequest request) {
        CvTemplateResponse response = cvTemplateService.createTemplate(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CvTemplateResponse> updateTemplate(
            @PathVariable Long id,
            @Valid @RequestBody CvTemplateRequest request) {
        CvTemplateResponse response = cvTemplateService.updateTemplate(id, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        cvTemplateService.deleteTemplate(id);
        return ResponseEntity.ok().build();
    }
    
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> toggleTemplateStatus(
            @PathVariable Long id,
            @RequestParam Boolean isActive) {
        cvTemplateService.toggleTemplateStatus(id, isActive);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping
    public ResponseEntity<List<CvTemplateResponse>> getAllTemplates() {
        List<CvTemplateResponse> templates = cvTemplateService.getAllTemplates();
        return ResponseEntity.ok(templates);
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<CvTemplateResponse>> getActiveTemplates() {
        List<CvTemplateResponse> templates = cvTemplateService.getActiveTemplates();
        return ResponseEntity.ok(templates);
    }
    
    @GetMapping("/free")
    public ResponseEntity<List<CvTemplateResponse>> getFreeTemplates() {
        List<CvTemplateResponse> templates = cvTemplateService.getFreeTemplates();
        return ResponseEntity.ok(templates);
    }
    
    @GetMapping("/premium")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CvTemplateResponse>> getPremiumTemplates() {
        List<CvTemplateResponse> templates = cvTemplateService.getPremiumTemplates();
        return ResponseEntity.ok(templates);
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<CvTemplateResponse>> getTemplatesByCategory(@PathVariable String category) {
        List<CvTemplateResponse> templates = cvTemplateService.getTemplatesByCategory(category);
        return ResponseEntity.ok(templates);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<CvTemplateResponse>> searchTemplates(@RequestParam String keyword) {
        List<CvTemplateResponse> templates = cvTemplateService.searchTemplates(keyword);
        return ResponseEntity.ok(templates);
    }
    
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = cvTemplateService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CvTemplateResponse> getTemplateById(@PathVariable Long id) {
        CvTemplateResponse template = cvTemplateService.getTemplateById(id);
        return ResponseEntity.ok(template);
    }
    
    @PostMapping("/{templateId}/build-cv")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Map<String, Object>> buildCvFromTemplate(
            @PathVariable Long templateId,
            @RequestBody Map<String, Object> cvData) {
        Map<String, Object> response = Map.of(
            "message", "CV generation from template will be implemented soon",
            "templateId", templateId,
            "status", "PENDING"
        );
        return ResponseEntity.ok(response);
    }
}