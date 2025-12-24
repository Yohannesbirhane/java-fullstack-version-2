package com.jobportal.backend.service;

import com.jobportal.backend.entity.Cv;
import com.jobportal.backend.entity.Job;
import com.jobportal.backend.entity.JobApplication;
import com.jobportal.backend.entity.User;
import com.jobportal.backend.enums.ApplicationStatus;
import com.jobportal.backend.repository.ApplicationRepository;
import com.jobportal.backend.repository.CvRepository;
import com.jobportal.backend.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {
    
    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserService userService;
    private final CvRepository cvRepository;
    
    @Transactional
    public Map<String, Object> applyForJob(Map<String, Object> applicationData) {
        User currentUser = userService.getCurrentUser();
        
        if (!currentUser.isJobSeeker()) {
            throw new RuntimeException("Only job seekers can apply for jobs");
        }

        Cv defaultCv = cvRepository
                .findByUserIdAndIsDefaultAndIsActiveAndIsUploadedCv(currentUser.getId(), true, true, true)
                .orElseThrow(() -> new RuntimeException("Default uploaded CV (PDF) is required to apply. Please upload a PDF CV and set it as default."));

        String cvNameForCheck = defaultCv.getOriginalFileName() != null ? defaultCv.getOriginalFileName() : defaultCv.getFileName();
        String cvNameLower = cvNameForCheck == null ? "" : cvNameForCheck.toLowerCase();
        if (!cvNameLower.endsWith(".pdf")) {
            throw new RuntimeException("Default CV must be a PDF file to apply.");
        }
        
        Long jobId = Long.valueOf(applicationData.get("jobId").toString());
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        
        // Check if already applied
        if (applicationRepository.findByJobSeekerIdAndJobId(currentUser.getId(), jobId).isPresent()) {
            throw new RuntimeException("You have already applied for this job");
        }
        
        JobApplication application = JobApplication.builder()
                .jobSeeker(currentUser)
                .job(job)
                .cv(defaultCv)
                .coverLetter((String) applicationData.get("coverLetter"))
                .status(ApplicationStatus.PENDING)
                .appliedAt(LocalDateTime.now())
                .build();
        
        application = applicationRepository.save(application);
        
        return mapApplicationToResponse(application);
    }

    public Map<String, Object> downloadApplicationCv(Long applicationId) throws IOException {
        User currentUser = userService.getCurrentUser();
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        boolean allowed = false;
        if (currentUser.isAdmin()) {
            allowed = true;
        } else if (currentUser.isEmployer()) {
            allowed = application.getJob() != null && application.getJob().getEmployer() != null
                    && application.getJob().getEmployer().getId().equals(currentUser.getId());
        } else if (currentUser.isJobSeeker()) {
            allowed = application.getJobSeeker() != null && application.getJobSeeker().getId().equals(currentUser.getId());
        }

        if (!allowed) {
            throw new RuntimeException("Not authorized to access this CV");
        }

        Cv cv = application.getCv();
        if (cv == null) {
            throw new RuntimeException("No CV attached to this application");
        }

        if (!Boolean.TRUE.equals(cv.getIsUploadedCv())) {
            throw new RuntimeException("Only uploaded CV files can be downloaded");
        }

        if (cv.getFilePath() == null || cv.getFilePath().trim().isEmpty()) {
            throw new RuntimeException("CV file path is missing");
        }

        try {
            Path filePath = Paths.get(cv.getFilePath()).toAbsolutePath().normalize();
            if (!Files.exists(filePath)) {
                throw new RuntimeException("CV file not found on disk");
            }

            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("CV file is not readable");
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            String filename = cv.getOriginalFileName();
            if (filename == null || filename.trim().isEmpty()) {
                filename = "cv.pdf";
            }

            Map<String, Object> result = new HashMap<>();
            result.put("resource", resource);
            result.put("contentType", contentType);
            result.put("filename", filename);
            return result;
        } catch (MalformedURLException ex) {
            throw new RuntimeException("Invalid CV file path");
        }
    }
    
    public List<Map<String, Object>> getApplicationsByCurrentUser() {
        User currentUser = userService.getCurrentUser();
        List<JobApplication> applications = applicationRepository.findByJobSeekerId(currentUser.getId());
        return applications.stream()
                .map(this::mapApplicationToResponse)
                .collect(Collectors.toList());
    }
    
    public List<Map<String, Object>> getApplicationsByJob(Long jobId) {
        List<JobApplication> applications = applicationRepository.findByJobId(jobId);
        return applications.stream()
                .map(this::mapApplicationToResponse)
                .collect(Collectors.toList());
    }
    
    public List<Map<String, Object>> getApplicationsForCurrentEmployer() {
        User currentUser = userService.getCurrentUser();
        if (!currentUser.isEmployer()) {
            throw new RuntimeException("Not authorized to view employer applications");
        }

        Long employerId = currentUser.getId();
        List<JobApplication> applications = applicationRepository.findByEmployerId(employerId);
        return applications.stream().map(this::mapApplicationToResponse).collect(Collectors.toList());
    }
    
    @Transactional
    public void updateApplicationStatus(Long applicationId, ApplicationStatus status) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        
        // Check if current user is the employer for this job
        User currentUser = userService.getCurrentUser();
        if (!application.getJob().getEmployer().getId().equals(currentUser.getId()) && !currentUser.isAdmin()) {
            throw new RuntimeException("Not authorized to update this application");
        }
        
        application.setStatus(status);
        applicationRepository.save(application);
    }
    
    public Map<String, Long> getApplicationStats() {
        User currentUser = userService.getCurrentUser();
        Map<String, Long> stats = new HashMap<>();
        
        if (currentUser.isJobSeeker()) {
            stats.put("total", applicationRepository.countByJobSeekerId(currentUser.getId()));
            for (ApplicationStatus status : ApplicationStatus.values()) {
                long count = applicationRepository.findByJobSeekerIdAndStatus(currentUser.getId(), status).size();
                stats.put(status.name().toLowerCase(), count);
            }
        } else if (currentUser.isEmployer()) {
            // Get stats for employer's jobs
            long total = applicationRepository.findByEmployerId(currentUser.getId()).size();
            stats.put("total", total);
            
            for (ApplicationStatus status : ApplicationStatus.values()) {
                long count = applicationRepository.findByEmployerIdAndStatus(currentUser.getId(), status).size();
                stats.put(status.name().toLowerCase(), count);
            }
        }
        
        return stats;
    }
    
    @Transactional
    public void withdrawApplication(Long applicationId) {
        User currentUser = userService.getCurrentUser();
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        
        // Check if current user is the applicant
        if (!application.getJobSeeker().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Not authorized to withdraw this application");
        }
        
        // Check if application can be withdrawn (only PENDING or REVIEWED)
        if (application.getStatus() == ApplicationStatus.SHORTLISTED || 
            application.getStatus() == ApplicationStatus.HIRED) {
            throw new RuntimeException("Cannot withdraw application with status: " + application.getStatus());
        }
        
        applicationRepository.delete(application);
    }
    
    // NEW DASHBOARD METHODS ADDED HERE
    public Long getTodaysApplicationsCount() {
        User currentUser = userService.getCurrentUser();
        LocalDateTime startOfDay = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.now().with(LocalTime.MAX);
        
        if (currentUser.isEmployer()) {
            return applicationRepository.findByEmployerId(currentUser.getId()).stream()
                    .filter(app -> app.getAppliedAt().isAfter(startOfDay) && app.getAppliedAt().isBefore(endOfDay))
                    .count();
        } else if (currentUser.isJobSeeker()) {
            return applicationRepository.findByJobSeekerId(currentUser.getId()).stream()
                    .filter(app -> app.getAppliedAt().isAfter(startOfDay) && app.getAppliedAt().isBefore(endOfDay))
                    .count();
        }
        
        return 0L;
    }
    // END OF NEW DASHBOARD METHODS
    
    private Map<String, Object> mapApplicationToResponse(JobApplication application) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", application.getId());
        response.put("coverLetter", application.getCoverLetter());
        response.put("status", application.getStatus());
        response.put("appliedAt", application.getAppliedAt());
        response.put("updatedAt", application.getUpdatedAt());
        
        // Job seeker info
        if (application.getJobSeeker() != null) {
            Map<String, Object> jobSeekerInfo = new HashMap<>();
            jobSeekerInfo.put("id", application.getJobSeeker().getId());
            jobSeekerInfo.put("firstName", application.getJobSeeker().getFirstName());
            jobSeekerInfo.put("lastName", application.getJobSeeker().getLastName());
            jobSeekerInfo.put("email", application.getJobSeeker().getEmail());
            jobSeekerInfo.put("phone", application.getJobSeeker().getPhone());
            response.put("jobSeeker", jobSeekerInfo);
        }
        
        // Job info
        if (application.getJob() != null) {
            Map<String, Object> jobInfo = new HashMap<>();
            jobInfo.put("id", application.getJob().getId());
            jobInfo.put("title", application.getJob().getTitle());
            jobInfo.put("companyName", application.getJob().getEmployer().getCompanyName());
            jobInfo.put("location", application.getJob().getLocation());
            response.put("job", jobInfo);
        }
        
        // CV info if exists
        if (application.getCv() != null) {
            Map<String, Object> cvInfo = new HashMap<>();
            cvInfo.put("id", application.getCv().getId());
            cvInfo.put("fileName", application.getCv().getFileName());
            cvInfo.put("cvName", application.getCv().getCvName());
            response.put("cv", cvInfo);
        }
        
        return response;
    }
}