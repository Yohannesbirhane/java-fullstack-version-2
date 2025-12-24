package com.jobportal.backend.controller;

import com.jobportal.backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final CvService cvService;
    private final UserService userService;
    private final JobAlertService jobAlertService;
    
    @GetMapping("/jobseeker")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Map<String, Object>> getJobSeekerDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Get CV stats
        Map<String, Long> cvStats = cvService.getCvStats();
        dashboard.put("cvStats", cvStats);
        
        // Get application stats
        Map<String, Long> applicationStats = applicationService.getApplicationStats();
        dashboard.put("applicationStats", applicationStats);
        
        // Get active job alerts count
        long activeAlerts = jobAlertService.getActiveJobAlertsCount();
        dashboard.put("activeJobAlerts", activeAlerts);
        
        // Get profile completeness percentage
        int profileCompleteness = userService.getProfileCompleteness();
        dashboard.put("profileCompleteness", profileCompleteness);
        
        // Quick actions
        Map<String, Boolean> quickActions = new HashMap<>();
        quickActions.put("hasDefaultCv", cvStats.getOrDefault("default", 0L) > 0);
        quickActions.put("hasActiveApplications", applicationStats.getOrDefault("total", 0L) > 0);
        quickActions.put("hasJobAlerts", activeAlerts > 0);
        dashboard.put("quickActions", quickActions);
        
        return ResponseEntity.ok(dashboard);
    }
    
    @GetMapping("/employer")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<Map<String, Object>> getEmployerDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Get job stats
        Map<String, Long> jobStats = jobService.getEmployerJobStats();
        dashboard.put("jobStats", jobStats);
        
        // Get application stats
        Map<String, Long> applicationStats = applicationService.getApplicationStats();
        dashboard.put("applicationStats", applicationStats);
        
        // Get active jobs count
        long activeJobs = jobStats.getOrDefault("active", 0L);
        dashboard.put("activeJobs", activeJobs);
        
        // Get today's applications
        long todaysApplications = applicationService.getTodaysApplicationsCount();
        dashboard.put("todaysApplications", todaysApplications);
        
        // Get pending applications count
        long pendingApplications = applicationStats.getOrDefault("pending", 0L);
        dashboard.put("pendingApplications", pendingApplications);
        
        // Quick stats
        Map<String, Long> quickStats = new HashMap<>();
        quickStats.put("totalJobs", jobStats.getOrDefault("total", 0L));
        quickStats.put("totalApplications", applicationStats.getOrDefault("total", 0L));
        quickStats.put("hiredCount", applicationStats.getOrDefault("hired", 0L));
        dashboard.put("quickStats", quickStats);
        
        return ResponseEntity.ok(dashboard);
    }
    
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAdminDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // System statistics
        Map<String, Long> systemStats = userService.getSystemStatistics();
        dashboard.put("systemStats", systemStats);
        
        // Pending approvals (employers needing approval)
        long pendingApprovals = userService.getPendingApprovalsCount();
        dashboard.put("pendingApprovals", pendingApprovals);
        
        // Platform growth (last 30 days)
        Map<String, Long> growthStats = userService.getGrowthStatistics(30);
        dashboard.put("growthStats", growthStats);
        
        // Active users count
        long activeUsers = systemStats.getOrDefault("activeUsers", 0L);
        dashboard.put("activeUsers", activeUsers);
        
        return ResponseEntity.ok(dashboard);
    }
}