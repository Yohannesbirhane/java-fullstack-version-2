package com.jobportal.backend.controller;

import com.jobportal.backend.dto.CvRequest;
import com.jobportal.backend.dto.CvResponse;
import com.jobportal.backend.service.CvService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cvs")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class CvController {
    
    private final CvService cvService;
    
    @PostMapping("/upload")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<CvResponse> uploadCv(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "cvName", required = false) String cvName,
            @RequestParam(value = "isDefault", required = false, defaultValue = "false") Boolean isDefault) {
        
        CvRequest request = new CvRequest();
        request.setFile(file);
        request.setCvName(cvName);
        request.setIsDefault(isDefault);
        
        CvResponse response = cvService.uploadCv(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/upload-with-details")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<CvResponse> uploadCvWithDetails(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "cvName", required = false) String cvName,
            @RequestParam(value = "fullName", required = false) String fullName,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "isDefault", required = false, defaultValue = "false") Boolean isDefault) {
        
        CvRequest request = new CvRequest();
        request.setFile(file);
        request.setCvName(cvName);
        request.setFullName(fullName);
        request.setEmail(email);
        request.setPhone(phone);
        request.setIsDefault(isDefault);
        
        CvResponse response = cvService.uploadCv(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/build")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<CvResponse> buildCv(@Valid @RequestBody CvRequest request) {
        CvResponse response = cvService.buildCv(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<List<CvResponse>> getAllCvs() {
        List<CvResponse> cvs = cvService.getAllCvsByUser();
        return ResponseEntity.ok(cvs);
    }
    
    @GetMapping("/active")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<List<CvResponse>> getActiveCvs() {
        List<CvResponse> cvs = cvService.getActiveCvsByUser();
        return ResponseEntity.ok(cvs);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<CvResponse> getCvById(@PathVariable Long id) {
        CvResponse cv = cvService.getCvById(id);
        return ResponseEntity.ok(cv);
    }
    
    @GetMapping("/default")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<CvResponse> getDefaultCv() {
        CvResponse cv = cvService.getDefaultCv();
        return ResponseEntity.ok(cv);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<CvResponse> updateCv(
            @PathVariable Long id,
            @Valid @RequestBody CvRequest request) {
        CvResponse response = cvService.updateCv(id, request);
        return ResponseEntity.ok(response);
    }
    
    @PatchMapping("/{id}/default")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Void> setAsDefault(@PathVariable Long id) {
        cvService.setAsDefaultCv(id);
        return ResponseEntity.ok().build();
    }
    
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Void> toggleCvStatus(
            @PathVariable Long id,
            @RequestParam Boolean isActive) {
        cvService.toggleCvStatus(id, isActive);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Void> deleteCv(@PathVariable Long id) {
        cvService.deleteCv(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{id}/download")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Resource> downloadCv(@PathVariable Long id) {
        try {
            Map<String, Object> downloadInfo = cvService.downloadCv(id);
            Resource resource = (Resource) downloadInfo.get("resource");
            String contentType = (String) downloadInfo.get("contentType");
            String filename = (String) downloadInfo.get("filename");
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/stats")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Map<String, Long>> getCvStats() {
        Map<String, Long> stats = cvService.getCvStats();
        return ResponseEntity.ok(stats);
    }
    
    // NEW DASHBOARD ENDPOINTS ADDED HERE
    @GetMapping("/templates/preview/{templateId}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Map<String, Object>> previewCvTemplate(@PathVariable Long templateId) {
        try {
            Map<String, Object> preview = new HashMap<>();
            preview.put("templateId", templateId);
            preview.put("message", "Template preview will be available soon");
            preview.put("status", "COMING_SOON");
            
            return ResponseEntity.ok(preview);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/generate-from-template")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Map<String, Object>> generateCvFromTemplate(@RequestBody Map<String, Object> request) {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "CV generation from template feature is under development");
            response.put("status", "DEVELOPMENT");
            response.put("requestData", request);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    // END OF NEW DASHBOARD ENDPOINTS
}