package com.jobportal.backend.dto;

import com.jobportal.backend.enums.JobType;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class JobAlertResponse {
    private Long id;
    private String keywords;
    private String location;
    private JobType jobType;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private String experienceLevel;
    private Boolean isActive;
    private String alertFrequency;
    private LocalDateTime createdAt;
    private Long userId;
}