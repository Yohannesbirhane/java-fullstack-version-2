package com.jobportal.backend.dto;

import com.jobportal.backend.enums.JobType;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class JobResponse {
    private Long id;
    private String title;
    private String description;
    private String location;
    private JobType jobType;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency;
    private String experienceLevel;
    private String requiredSkills;
    private String preferredSkills;
    private String benefits;
    private LocalDate applicationDeadline;
    private Boolean isActive;
    private Boolean isRemote;
    private Integer vacancies;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Employer information
    private Long employerId;
    private String employerName;
    private String employerEmail;
    private String companyName;
    private String companyIndustry;
}