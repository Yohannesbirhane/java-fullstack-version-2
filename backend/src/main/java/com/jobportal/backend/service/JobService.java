package com.jobportal.backend.service;

import com.jobportal.backend.dto.JobRequest;
import com.jobportal.backend.dto.JobResponse;
import com.jobportal.backend.entity.Job;
import com.jobportal.backend.entity.User;
import com.jobportal.backend.enums.JobType;
import com.jobportal.backend.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {
    
    private final JobRepository jobRepository;
    private final UserService userService;
    
    @Transactional
    public JobResponse createJob(JobRequest jobRequest) {
        User currentUser = userService.getCurrentUser();
        
        if (!currentUser.isEmployer()) {
            throw new RuntimeException("Only employers can post jobs");
        }
        
        if (Boolean.FALSE.equals(currentUser.getIsApproved())) {
            throw new RuntimeException("Employer account not approved yet");
        }
        
        Job job = Job.builder()
                .title(jobRequest.getTitle())
                .description(jobRequest.getDescription())
                .location(jobRequest.getLocation())
                .jobType(jobRequest.getJobType())
                .salaryMin(jobRequest.getSalaryMin())
                .salaryMax(jobRequest.getSalaryMax())
                .salaryCurrency(jobRequest.getSalaryCurrency())
                .experienceLevel(jobRequest.getExperienceLevel())
                .requiredSkills(jobRequest.getRequiredSkills())
                .preferredSkills(jobRequest.getPreferredSkills())
                .benefits(jobRequest.getBenefits())
                .applicationDeadline(jobRequest.getApplicationDeadline())
                .isActive(true)
                .isRemote(jobRequest.getIsRemote())
                .vacancies(jobRequest.getVacancies())
                .employer(currentUser)
                .build();
        
        job = jobRepository.save(job);
        return mapJobToResponse(job);
    }
    
    @Transactional
    public JobResponse updateJob(Long jobId, JobRequest jobRequest) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        User currentUser = userService.getCurrentUser();
        if (!job.getEmployer().getId().equals(currentUser.getId()) && !currentUser.isAdmin()) {
            throw new RuntimeException("Not authorized to update this job");
        }
        
        job.setTitle(jobRequest.getTitle());
        job.setDescription(jobRequest.getDescription());
        job.setLocation(jobRequest.getLocation());
        job.setJobType(jobRequest.getJobType());
        job.setSalaryMin(jobRequest.getSalaryMin());
        job.setSalaryMax(jobRequest.getSalaryMax());
        job.setSalaryCurrency(jobRequest.getSalaryCurrency());
        job.setExperienceLevel(jobRequest.getExperienceLevel());
        job.setRequiredSkills(jobRequest.getRequiredSkills());
        job.setPreferredSkills(jobRequest.getPreferredSkills());
        job.setBenefits(jobRequest.getBenefits());
        job.setApplicationDeadline(jobRequest.getApplicationDeadline());
        job.setIsRemote(jobRequest.getIsRemote());
        job.setVacancies(jobRequest.getVacancies());
        
        job = jobRepository.save(job);
        return mapJobToResponse(job);
    }
    
    @Transactional
    public void deleteJob(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        User currentUser = userService.getCurrentUser();
        if (!job.getEmployer().getId().equals(currentUser.getId()) && !currentUser.isAdmin()) {
            throw new RuntimeException("Not authorized to delete this job");
        }
        
        jobRepository.delete(job);
    }
    
    @Transactional
    public void toggleJobStatus(Long jobId, Boolean isActive) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        User currentUser = userService.getCurrentUser();
        if (!job.getEmployer().getId().equals(currentUser.getId()) && !currentUser.isAdmin()) {
            throw new RuntimeException("Not authorized to update this job");
        }
        
        job.setIsActive(isActive);
        jobRepository.save(job);
    }
    
    public JobResponse getJobById(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        // Check if job is active or user is employer/admin
        User currentUser = userService.getCurrentUser();
        if (!job.getIsActive() && 
            !job.getEmployer().getId().equals(currentUser.getId()) && 
            !currentUser.isAdmin()) {
            throw new RuntimeException("Job not found");
        }
        
        return mapJobToResponse(job);
    }
    
    public List<JobResponse> getAllActiveJobs() {
        return jobRepository.findByIsActive(true).stream()
                .map(this::mapJobToResponse)
                .collect(Collectors.toList());
    }
    
    public List<JobResponse> searchJobs(String keyword) {
        return jobRepository.searchJobs(keyword).stream()
                .map(this::mapJobToResponse)
                .collect(Collectors.toList());
    }
    
    public List<JobResponse> filterJobs(String location, JobType jobType, 
                                       Double minSalary, Double maxSalary) {
        return jobRepository.filterJobs(location, jobType, minSalary, maxSalary).stream()
                .map(this::mapJobToResponse)
                .collect(Collectors.toList());
    }
    
    public List<JobResponse> getJobsByEmployer(Long employerId) {
        User currentUser = userService.getCurrentUser();
        if (!currentUser.getId().equals(employerId) && !currentUser.isAdmin()) {
            throw new RuntimeException("Not authorized to view these jobs");
        }
        
        return jobRepository.findByEmployerId(employerId).stream()
                .map(this::mapJobToResponse)
                .collect(Collectors.toList());
    }
    
    // NEW DASHBOARD METHODS ADDED HERE
    public Map<String, Long> getEmployerJobStats() {
        User currentUser = userService.getCurrentUser();
        
        if (!currentUser.isEmployer()) {
            throw new RuntimeException("Only employers can view job stats");
        }
        
        Map<String, Long> stats = new HashMap<>();
        
        // Total jobs
        Long totalJobs = (long) jobRepository.findByEmployerId(currentUser.getId()).size();
        stats.put("total", totalJobs);
        
        // Active jobs
        Long activeJobs = (long) jobRepository.findByEmployerIdAndIsActive(currentUser.getId(), true).size();
        stats.put("active", activeJobs);
        
        // Inactive jobs
        Long inactiveJobs = (long) jobRepository.findByEmployerIdAndIsActive(currentUser.getId(), false).size();
        stats.put("inactive", inactiveJobs);
        
        return stats;
    }
    
    public Map<String, Object> getRecommendedJobs() {
        User currentUser = userService.getCurrentUser();
        
        if (!currentUser.isJobSeeker()) {
            throw new RuntimeException("Only job seekers can get recommended jobs");
        }
        
        Map<String, Object> recommendations = new HashMap<>();
        
        // Get all active jobs
        List<Job> allActiveJobs = jobRepository.findByIsActive(true);
        
        // Get recent jobs (last 7 days)
        List<JobResponse> recentJobs = new ArrayList<>();
        for (Job job : allActiveJobs) {
            if (job.getCreatedAt().isAfter(LocalDateTime.now().minusDays(7))) {
                recentJobs.add(mapJobToResponse(job));
            }
        }
        
        // Limit recent jobs to 5
        if (recentJobs.size() > 5) {
            recentJobs = recentJobs.subList(0, 5);
        }
        
        recommendations.put("recentJobs", recentJobs);
        recommendations.put("totalActiveJobs", allActiveJobs.size());
        
        return recommendations;
    }
    // END OF NEW DASHBOARD METHODS
    
    private JobResponse mapJobToResponse(Job job) {
        JobResponse response = new JobResponse();
        response.setId(job.getId());
        response.setTitle(job.getTitle());
        response.setDescription(job.getDescription());
        response.setLocation(job.getLocation());
        response.setJobType(job.getJobType());
        response.setSalaryMin(job.getSalaryMin());
        response.setSalaryMax(job.getSalaryMax());
        response.setSalaryCurrency(job.getSalaryCurrency());
        response.setExperienceLevel(job.getExperienceLevel());
        response.setRequiredSkills(job.getRequiredSkills());
        response.setPreferredSkills(job.getPreferredSkills());
        response.setBenefits(job.getBenefits());
        response.setApplicationDeadline(job.getApplicationDeadline());
        response.setIsActive(job.getIsActive());
        response.setIsRemote(job.getIsRemote());
        response.setVacancies(job.getVacancies());
        response.setCreatedAt(job.getCreatedAt());
        response.setUpdatedAt(job.getUpdatedAt());
        
        // Employer info
        response.setEmployerId(job.getEmployer().getId());
        response.setEmployerName(job.getEmployer().getFullName());
        response.setEmployerEmail(job.getEmployer().getEmail());
        response.setCompanyName(job.getEmployer().getCompanyName());
        response.setCompanyIndustry(job.getEmployer().getCompanyIndustry());
        
        return response;
    }
}