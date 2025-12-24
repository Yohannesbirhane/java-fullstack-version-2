package com.jobportal.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CvTemplateRequest {
    
    @NotBlank(message = "Template name is required")
    private String name;
    
    private String description;
    private String thumbnailUrl;
    private String htmlContent;
    private String cssContent;
    private Boolean isActive;
    private Boolean isPremium;
    private String category;
    private String fieldsConfig;
}