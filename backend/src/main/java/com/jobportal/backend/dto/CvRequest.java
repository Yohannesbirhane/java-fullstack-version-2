package com.jobportal.backend.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class CvRequest {
    
    @Size(max = 100, message = "CV name must be less than 100 characters")
    private String cvName;
    
    private MultipartFile file;
    
    @Size(max = 100, message = "Full name must be less than 100 characters")
    private String fullName;
    
    @Size(max = 100, message = "Email must be less than 100 characters")
    private String email;
    
    @Size(max = 20, message = "Phone must be less than 20 characters")
    private String phone;
    
    @Size(max = 500, message = "Address must be less than 500 characters")
    private String address;
    
    @Size(max = 2000, message = "Summary must be less than 2000 characters")
    private String summary;
    
    @Size(max = 4000, message = "Education must be less than 4000 characters")
    private String education;
    
    @Size(max = 4000, message = "Experience must be less than 4000 characters")
    private String experience;
    
    @Size(max = 2000, message = "Skills must be less than 2000 characters")
    private String skills;
    
    @Size(max = 2000, message = "Certifications must be less than 2000 characters")
    private String certifications;
    
    @Size(max = 1000, message = "Languages must be less than 1000 characters")
    private String languages;
    
    private Boolean isDefault;
}