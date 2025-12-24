package com.jobportal.backend.dto;

import com.jobportal.backend.enums.JobType;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class JobAlertRequest {
    
    @Size(max = 500, message = "Keywords must be less than 500 characters")
    private String keywords;
    
    @Size(max = 100, message = "Location must be less than 100 characters")
    private String location;
    
    private JobType jobType;
    
    private BigDecimal minSalary;
    
    private BigDecimal maxSalary;
    
    @Size(max = 50, message = "Experience level must be less than 50 characters")
    private String experienceLevel;
    
    private String alertFrequency; // DAILY, WEEKLY, INSTANT
}