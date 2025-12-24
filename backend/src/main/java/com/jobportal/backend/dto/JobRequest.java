package com.jobportal.backend.dto;

import com.jobportal.backend.enums.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class JobRequest {
    
    @NotBlank(message = "Job title is required")
    @Size(max = 200, message = "Job title must be less than 200 characters")
    private String title;
    
    @NotBlank(message = "Job description is required")
    @Size(max = 4000, message = "Description must be less than 4000 characters")
    private String description;
    
    @NotBlank(message = "Location is required")
    @Size(max = 100, message = "Location must be less than 100 characters")
    private String location;
    
    @NotNull(message = "Job type is required")
    private JobType jobType;
    
    private BigDecimal salaryMin;
    
    private BigDecimal salaryMax;
    
    private String salaryCurrency;
    
    private String experienceLevel;
    
    private String requiredSkills;
    
    private String preferredSkills;
    
    private String benefits;
    
    private LocalDate applicationDeadline;
    
    private Boolean isRemote;
    
    private Integer vacancies;
}