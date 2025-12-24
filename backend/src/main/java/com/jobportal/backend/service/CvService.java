package com.jobportal.backend.service;

import com.jobportal.backend.dto.CvRequest;
import com.jobportal.backend.dto.CvResponse;
import com.jobportal.backend.entity.Cv;
import com.jobportal.backend.entity.User;
import com.jobportal.backend.repository.CvRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CvService {
    
    private final CvRepository cvRepository;
    private final UserService userService;
    
    @Value("${file.upload-dir:uploads}")
    private String uploadDir;
    
    private Path fileStorageLocation;
    
    @PostConstruct
    public void init() {
        try {
            // Create upload directory if it doesn't exist
            this.fileStorageLocation = Paths.get(uploadDir, "cvs").toAbsolutePath().normalize();
            Files.createDirectories(this.fileStorageLocation);
            System.out.println("CV upload directory initialized: " + this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create upload directory: " + ex.getMessage(), ex);
        }
    }
    
    @Transactional
    public CvResponse uploadCv(CvRequest request) {
        User currentUser = userService.getCurrentUser();
        
        if (!currentUser.isJobSeeker()) {
            throw new RuntimeException("Only job seekers can upload CVs");
        }
        
        MultipartFile file = request.getFile();
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is required for upload");
        }
        
        try {
            // Validate file
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.trim().isEmpty()) {
                throw new RuntimeException("Invalid file name");
            }
            
            // Get file extension and validate
            String fileExtension = getFileExtension(originalFilename);
            if (!isValidFileType(fileExtension)) {
                throw new RuntimeException("Invalid file type. Allowed types: PDF, DOC, DOCX");
            }
            
            // Validate file size (5MB max)
            long fileSize = file.getSize();
            if (fileSize > 5 * 1024 * 1024) {
                throw new RuntimeException("File size exceeds 5MB limit");
            }
            
            // Generate unique filename
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
            
            // Copy file to storage location
            Path targetLocation = this.fileStorageLocation.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            
            System.out.println("File saved successfully: " + targetLocation);
            
            // Handle default CV setting
            if (Boolean.TRUE.equals(request.getIsDefault())) {
                unsetPreviousDefaultCv(currentUser.getId());
            }
            
            // Create CV entity
            Cv cv = Cv.builder()
                    .fileName(uniqueFilename)
                    .originalFileName(originalFilename)
                    .fileType(file.getContentType())
                    .fileSize(fileSize)
                    .filePath(targetLocation.toString())
                    .isUploadedCv(true)
                    .cvName(request.getCvName() != null && !request.getCvName().trim().isEmpty() ? 
                            request.getCvName() : 
                            originalFilename.substring(0, Math.min(originalFilename.length(), 100)))
                    .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
                    .isActive(true)
                    .user(currentUser)
                    .createdAt(LocalDateTime.now())
                    .build();
            
            // Set additional user info if provided
            if (request.getFullName() != null && !request.getFullName().trim().isEmpty()) {
                cv.setFullName(request.getFullName());
            }
            if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
                cv.setEmail(request.getEmail());
            }
            if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
                cv.setPhone(request.getPhone());
            }
            
            cv = cvRepository.save(cv);
            System.out.println("CV record saved to database with ID: " + cv.getId());
            
            return mapCvToResponse(cv);
            
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file: " + ex.getMessage(), ex);
        }
    }
    
    @Transactional
    public CvResponse buildCv(CvRequest request) {
        User currentUser = userService.getCurrentUser();
        
        if (!currentUser.isJobSeeker()) {
            throw new RuntimeException("Only job seekers can build CVs");
        }
        
        // Validate required fields for built CV
        if (request.getFullName() == null || request.getFullName().trim().isEmpty()) {
            throw new RuntimeException("Full name is required for built CV");
        }
        
        // Handle default CV setting
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            unsetPreviousDefaultCv(currentUser.getId());
        }
        
        // Create CV entity
        Cv cv = Cv.builder()
                .cvName(request.getCvName() != null && !request.getCvName().trim().isEmpty() ? 
                        request.getCvName() : "My CV")
                .fullName(request.getFullName())
                .email(request.getEmail() != null && !request.getEmail().trim().isEmpty() ? 
                        request.getEmail() : currentUser.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .summary(request.getSummary())
                .education(request.getEducation())
                .experience(request.getExperience())
                .skills(request.getSkills())
                .certifications(request.getCertifications())
                .languages(request.getLanguages())
                .isUploadedCv(false)
                .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
                .isActive(true)
                .user(currentUser)
                .createdAt(LocalDateTime.now())
                .build();
        
        cv = cvRepository.save(cv);
        return mapCvToResponse(cv);
    }
    
    @Transactional
    public CvResponse updateCv(Long cvId, CvRequest request) {
        User currentUser = userService.getCurrentUser();
        Cv cv = cvRepository.findByIdAndUserId(cvId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("CV not found"));
        
        // Update fields if provided
        if (request.getCvName() != null) {
            cv.setCvName(request.getCvName());
        }
        if (request.getFullName() != null) {
            cv.setFullName(request.getFullName());
        }
        if (request.getEmail() != null) {
            cv.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            cv.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            cv.setAddress(request.getAddress());
        }
        if (request.getSummary() != null) {
            cv.setSummary(request.getSummary());
        }
        if (request.getEducation() != null) {
            cv.setEducation(request.getEducation());
        }
        if (request.getExperience() != null) {
            cv.setExperience(request.getExperience());
        }
        if (request.getSkills() != null) {
            cv.setSkills(request.getSkills());
        }
        if (request.getCertifications() != null) {
            cv.setCertifications(request.getCertifications());
        }
        if (request.getLanguages() != null) {
            cv.setLanguages(request.getLanguages());
        }
        
        // Handle default CV setting
        if (request.getIsDefault() != null) {
            if (Boolean.TRUE.equals(request.getIsDefault())) {
                unsetPreviousDefaultCv(currentUser.getId(), cvId);
            }
            cv.setIsDefault(request.getIsDefault());
        }
        
        cv.setUpdatedAt(LocalDateTime.now());
        cv = cvRepository.save(cv);
        return mapCvToResponse(cv);
    }
    
    @Transactional
    public void setAsDefaultCv(Long cvId) {
        User currentUser = userService.getCurrentUser();
        Cv cv = cvRepository.findByIdAndUserId(cvId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("CV not found"));
        
        unsetPreviousDefaultCv(currentUser.getId(), cvId);
        
        cv.setIsDefault(true);
        cvRepository.save(cv);
    }
    
    @Transactional
    public void toggleCvStatus(Long cvId, Boolean isActive) {
        User currentUser = userService.getCurrentUser();
        Cv cv = cvRepository.findByIdAndUserId(cvId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("CV not found"));
        
        cv.setIsActive(isActive);
        cvRepository.save(cv);
    }
    
    @Transactional
    public void deleteCv(Long cvId) {
        User currentUser = userService.getCurrentUser();
        Cv cv = cvRepository.findByIdAndUserId(cvId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("CV not found"));
        
        // If it's an uploaded file, delete the physical file
        if (Boolean.TRUE.equals(cv.getIsUploadedCv()) && cv.getFileName() != null) {
            try {
                Path filePath = this.fileStorageLocation.resolve(cv.getFileName());
                boolean deleted = Files.deleteIfExists(filePath);
                if (deleted) {
                    System.out.println("Deleted physical file: " + filePath);
                }
            } catch (IOException e) {
                // Log warning but continue with DB deletion
                System.err.println("Warning: Could not delete physical file: " + cv.getFileName() + 
                                  ". Error: " + e.getMessage());
            }
        }
        
        cvRepository.delete(cv);
        System.out.println("Deleted CV record with ID: " + cvId);
    }
    
    public Map<String, Object> downloadCv(Long cvId) throws IOException {
        User currentUser = userService.getCurrentUser();
        Cv cv = cvRepository.findByIdAndUserId(cvId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("CV not found"));
        
        if (!Boolean.TRUE.equals(cv.getIsUploadedCv())) {
            throw new RuntimeException("Cannot download built CV. This CV was created via form.");
        }
        
        if (cv.getFileName() == null || cv.getFileName().trim().isEmpty()) {
            throw new RuntimeException("CV file not found in database");
        }
        
        try {
            Path filePath = this.fileStorageLocation.resolve(cv.getFileName()).normalize();
            
            // Check if file exists
            if (!Files.exists(filePath)) {
                throw new RuntimeException("File not found on disk: " + cv.getFileName());
            }
            
            Resource resource = new UrlResource(filePath.toUri());
            
            if (!resource.exists()) {
                throw new RuntimeException("Resource does not exist: " + filePath);
            }
            
            if (!resource.isReadable()) {
                throw new RuntimeException("File is not readable: " + filePath);
            }
            
            // Determine content type
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            // Determine filename for download
            String downloadFilename = cv.getOriginalFileName();
            if (downloadFilename == null || downloadFilename.trim().isEmpty()) {
                downloadFilename = "cv" + getFileExtension(cv.getFileName());
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("resource", resource);
            result.put("contentType", contentType);
            result.put("filename", downloadFilename);
            
            System.out.println("Preparing to download CV: " + downloadFilename);
            
            return result;
            
        } catch (MalformedURLException ex) {
            throw new RuntimeException("Invalid file path: " + ex.getMessage(), ex);
        }
    }
    
    public CvResponse getCvById(Long cvId) {
        User currentUser = userService.getCurrentUser();
        Cv cv = cvRepository.findByIdAndUserId(cvId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("CV not found"));
        return mapCvToResponse(cv);
    }
    
    public CvResponse getDefaultCv() {
        User currentUser = userService.getCurrentUser();
        Cv cv = cvRepository.findByUserIdAndIsDefault(currentUser.getId(), true)
                .orElseThrow(() -> new RuntimeException("No default CV found"));
        return mapCvToResponse(cv);
    }
    
    public List<CvResponse> getAllCvsByUser() {
        User currentUser = userService.getCurrentUser();
        List<Cv> cvs = cvRepository.findByUserId(currentUser.getId());
        return cvs.stream()
                .map(this::mapCvToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CvResponse> getActiveCvsByUser() {
        User currentUser = userService.getCurrentUser();
        List<Cv> cvs = cvRepository.findByUserIdAndIsActive(currentUser.getId(), true);
        return cvs.stream()
                .map(this::mapCvToResponse)
                .collect(Collectors.toList());
    }
    
    public Map<String, Long> getCvStats() {
        User currentUser = userService.getCurrentUser();
        Map<String, Long> stats = new HashMap<>();
        
        Long totalCvs = cvRepository.countByUserId(currentUser.getId());
        Long uploadedCvs = (long) cvRepository.findByUserIdAndIsUploadedCv(currentUser.getId(), true).size();
        Long builtCvs = (long) cvRepository.findByUserIdAndIsUploadedCv(currentUser.getId(), false).size();
        Long activeCvs = (long) cvRepository.findByUserIdAndIsActive(currentUser.getId(), true).size();
        
        stats.put("total", totalCvs);
        stats.put("uploaded", uploadedCvs);
        stats.put("built", builtCvs);
        stats.put("active", activeCvs);
        
        // Count default CVs
        Long defaultCvs = cvRepository.findByUserIdAndIsDefault(currentUser.getId(), true)
                .map(cv -> 1L)
                .orElse(0L);
        stats.put("default", defaultCvs);
        
        return stats;
    }
    
    // Helper method to unset previous default CV
    private void unsetPreviousDefaultCv(Long userId) {
        unsetPreviousDefaultCv(userId, null);
    }
    
    private void unsetPreviousDefaultCv(Long userId, Long excludeCvId) {
        cvRepository.findByUserIdAndIsDefault(userId, true)
                .ifPresent(existingDefault -> {
                    if (excludeCvId == null || !existingDefault.getId().equals(excludeCvId)) {
                        existingDefault.setIsDefault(false);
                        cvRepository.save(existingDefault);
                        System.out.println("Unset default CV with ID: " + existingDefault.getId());
                    }
                });
    }
    
    private CvResponse mapCvToResponse(Cv cv) {
        CvResponse response = new CvResponse();
        response.setId(cv.getId());
        response.setCvName(cv.getCvName());
        response.setFullName(cv.getFullName());
        response.setEmail(cv.getEmail());
        response.setPhone(cv.getPhone());
        response.setAddress(cv.getAddress());
        response.setSummary(cv.getSummary());
        response.setEducation(cv.getEducation());
        response.setExperience(cv.getExperience());
        response.setSkills(cv.getSkills());
        response.setCertifications(cv.getCertifications());
        response.setLanguages(cv.getLanguages());
        response.setFileName(cv.getFileName());
        response.setOriginalFileName(cv.getOriginalFileName());
        response.setFileType(cv.getFileType());
        response.setFileSize(cv.getFileSize());
        response.setFilePath(cv.getFilePath());
        response.setIsUploadedCv(cv.getIsUploadedCv());
        response.setIsDefault(cv.getIsDefault());
        response.setIsActive(cv.getIsActive());
        response.setCreatedAt(cv.getCreatedAt());
        response.setUpdatedAt(cv.getUpdatedAt());
        response.setUserId(cv.getUser().getId());
        return response;
    }
    
    private String getFileExtension(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        return lastDotIndex > 0 ? filename.substring(lastDotIndex).toLowerCase() : "";
    }
    
    private boolean isValidFileType(String extension) {
        String[] allowedExtensions = {".pdf", ".doc", ".docx"};
        for (String allowed : allowedExtensions) {
            if (extension.equals(allowed)) {
                return true;
            }
        }
        return false;
    }
}