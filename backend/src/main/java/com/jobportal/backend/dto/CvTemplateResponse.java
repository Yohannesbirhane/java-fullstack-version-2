package com.jobportal.backend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CvTemplateResponse {
    private Long id;
    private String name;
    private String description;
    private String thumbnailUrl;
    private String htmlContent;
    private String cssContent;
    private Boolean isActive;
    private Boolean isPremium;
    private String category;
    private String fieldsConfig;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdById;
    private String createdByName;
}