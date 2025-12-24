package com.jobportal.backend.service;

import com.jobportal.backend.dto.JobAlertRequest;
import com.jobportal.backend.dto.JobAlertResponse;
import com.jobportal.backend.entity.Job;
import com.jobportal.backend.entity.JobAlert;
import com.jobportal.backend.entity.User;
import com.jobportal.backend.enums.JobType;
import com.jobportal.backend.repository.JobAlertRepository;
import com.jobportal.backend.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobAlertService {
    
    private final JobAlertRepository jobAlertRepository;
    private final JobRepository jobRepository;
    private final UserService userService;
    
    @Transactional
    public JobAlertResponse createJobAlert(JobAlertRequest request) {
        User currentUser = userService.getCurrentUser();
        
        if (!currentUser.isJobSeeker()) {
            throw new RuntimeException("Only job seekers can create job alerts");
        }
        
        // Validate alert frequency
        if (!isValidAlertFrequency(request.getAlertFrequency())) {
            throw new RuntimeException("Invalid alert frequency. Allowed: DAILY, WEEKLY, INSTANT");
        }
        
        JobAlert jobAlert = JobAlert.builder()
                .keywords(request.getKeywords())
                .location(request.getLocation())
                .jobType(request.getJobType())
                .minSalary(request.getMinSalary())
                .maxSalary(request.getMaxSalary())
                .experienceLevel(request.getExperienceLevel())
                .isActive(true)
                .alertFrequency(request.getAlertFrequency())
                .user(currentUser)
                .createdAt(LocalDateTime.now())
                .build();
        
        jobAlert = jobAlertRepository.save(jobAlert);
        return mapJobAlertToResponse(jobAlert);
    }
    
    @Transactional
    public JobAlertResponse updateJobAlert(Long alertId, JobAlertRequest request) {
        User currentUser = userService.getCurrentUser();
        JobAlert jobAlert = jobAlertRepository.findByIdAndUserId(alertId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Job alert not found"));
        
        if (request.getKeywords() != null) jobAlert.setKeywords(request.getKeywords());
        if (request.getLocation() != null) jobAlert.setLocation(request.getLocation());
        if (request.getJobType() != null) jobAlert.setJobType(request.getJobType());
        if (request.getMinSalary() != null) jobAlert.setMinSalary(request.getMinSalary());
        if (request.getMaxSalary() != null) jobAlert.setMaxSalary(request.getMaxSalary());
        if (request.getExperienceLevel() != null) jobAlert.setExperienceLevel(request.getExperienceLevel());
        if (request.getAlertFrequency() != null) {
            if (!isValidAlertFrequency(request.getAlertFrequency())) {
                throw new RuntimeException("Invalid alert frequency");
            }
            jobAlert.setAlertFrequency(request.getAlertFrequency());
        }
        
        jobAlert = jobAlertRepository.save(jobAlert);
        return mapJobAlertToResponse(jobAlert);
    }
    
    @Transactional
    public void toggleJobAlertStatus(Long alertId, Boolean isActive) {
        User currentUser = userService.getCurrentUser();
        JobAlert jobAlert = jobAlertRepository.findByIdAndUserId(alertId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Job alert not found"));
        
        jobAlert.setIsActive(isActive);
        jobAlertRepository.save(jobAlert);
    }
    
    @Transactional
    public void deleteJobAlert(Long alertId) {
        User currentUser = userService.getCurrentUser();
        JobAlert jobAlert = jobAlertRepository.findByIdAndUserId(alertId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Job alert not found"));
        
        jobAlertRepository.delete(jobAlert);
    }
    
    public List<Map<String, Object>> triggerJobAlert(Long alertId) {
        User currentUser = userService.getCurrentUser();
        JobAlert jobAlert = jobAlertRepository.findByIdAndUserId(alertId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Job alert not found"));
        
        if (!jobAlert.getIsActive()) {
            throw new RuntimeException("Job alert is not active");
        }
        
        return findMatchingJobs(jobAlert);
    }
    
    public List<Map<String, Object>> getMatchingJobs(Long alertId) {
        User currentUser = userService.getCurrentUser();
        JobAlert jobAlert = jobAlertRepository.findByIdAndUserId(alertId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Job alert not found"));
        
        return findMatchingJobs(jobAlert);
    }
    
    public JobAlertResponse getJobAlertById(Long alertId) {
        User currentUser = userService.getCurrentUser();
        JobAlert jobAlert = jobAlertRepository.findByIdAndUserId(alertId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Job alert not found"));
        return mapJobAlertToResponse(jobAlert);
    }
    
    public List<JobAlertResponse> getAllJobAlertsByUser() {
        User currentUser = userService.getCurrentUser();
        return jobAlertRepository.findByUserId(currentUser.getId()).stream()
                .map(this::mapJobAlertToResponse)
                .collect(Collectors.toList());
    }
    
    public List<JobAlertResponse> getActiveJobAlertsByUser() {
        User currentUser = userService.getCurrentUser();
        return jobAlertRepository.findByUserIdAndIsActive(currentUser.getId(), true).stream()
                .map(this::mapJobAlertToResponse)
                .collect(Collectors.toList());
    }
    
    // NEW DASHBOARD METHOD ADDED HERE
    public Long getActiveJobAlertsCount() {
        User currentUser = userService.getCurrentUser();
        return (long) jobAlertRepository.findByUserIdAndIsActive(currentUser.getId(), true).size();
    }
    // END OF NEW DASHBOARD METHOD
    
    public List<Map<String, Object>> findMatchingJobs(JobAlert alert) {
        List<Job> allActiveJobs = jobRepository.findByIsActive(true);
        List<Map<String, Object>> matchingJobs = new ArrayList<>();
        
        for (Job job : allActiveJobs) {
            if (matchesAlert(alert, job)) {
                Map<String, Object> jobInfo = new HashMap<>();
                jobInfo.put("id", job.getId());
                jobInfo.put("title", job.getTitle());
                jobInfo.put("companyName", job.getEmployer().getCompanyName());
                jobInfo.put("location", job.getLocation());
                jobInfo.put("jobType", job.getJobType());
                jobInfo.put("salaryMin", job.getSalaryMin());
                jobInfo.put("salaryMax", job.getSalaryMax());
                jobInfo.put("experienceLevel", job.getExperienceLevel());
                jobInfo.put("createdAt", job.getCreatedAt());
                matchingJobs.add(jobInfo);
            }
        }
        
        return matchingJobs;
    }
    
    private boolean matchesAlert(JobAlert alert, Job job) {
        // Check keywords
        if (alert.getKeywords() != null && !alert.getKeywords().trim().isEmpty()) {
            String[] keywords = alert.getKeywords().toLowerCase().split(",");
            boolean keywordMatch = false;
            String jobTitle = job.getTitle().toLowerCase();
            String jobDesc = job.getDescription().toLowerCase();
            String jobSkills = job.getRequiredSkills() != null ? job.getRequiredSkills().toLowerCase() : "";
            
            for (String keyword : keywords) {
                keyword = keyword.trim();
                if (jobTitle.contains(keyword) || 
                    jobDesc.contains(keyword) || 
                    jobSkills.contains(keyword)) {
                    keywordMatch = true;
                    break;
                }
            }
            if (!keywordMatch) return false;
        }
        
        // Check location
        if (alert.getLocation() != null && !alert.getLocation().trim().isEmpty()) {
            if (!job.getLocation().toLowerCase().contains(alert.getLocation().toLowerCase())) {
                return false;
            }
        }
        
        // Check job type
        if (alert.getJobType() != null && !alert.getJobType().equals(job.getJobType())) {
            return false;
        }
        
        // Check salary range
        if (alert.getMinSalary() != null && job.getSalaryMin() != null) {
            if (job.getSalaryMin().compareTo(alert.getMinSalary()) < 0) {
                return false;
            }
        }
        if (alert.getMaxSalary() != null && job.getSalaryMax() != null) {
            if (job.getSalaryMax().compareTo(alert.getMaxSalary()) > 0) {
                return false;
            }
        }
        
        // Check experience level
        if (alert.getExperienceLevel() != null && job.getExperienceLevel() != null) {
            if (!job.getExperienceLevel().equalsIgnoreCase(alert.getExperienceLevel())) {
                return false;
            }
        }
        
        return true;
    }
    
    private JobAlertResponse mapJobAlertToResponse(JobAlert alert) {
        JobAlertResponse response = new JobAlertResponse();
        response.setId(alert.getId());
        response.setKeywords(alert.getKeywords());
        response.setLocation(alert.getLocation());
        response.setJobType(alert.getJobType());
        response.setMinSalary(alert.getMinSalary());
        response.setMaxSalary(alert.getMaxSalary());
        response.setExperienceLevel(alert.getExperienceLevel());
        response.setIsActive(alert.getIsActive());
        response.setAlertFrequency(alert.getAlertFrequency());
        response.setCreatedAt(alert.getCreatedAt());
        response.setUserId(alert.getUser().getId());
        return response;
    }
    
    private boolean isValidAlertFrequency(String frequency) {
        if (frequency == null) return false;
        String normalized = frequency.toUpperCase();
        return normalized.equals("DAILY") || 
               normalized.equals("WEEKLY") || 
               normalized.equals("INSTANT");
    }
}