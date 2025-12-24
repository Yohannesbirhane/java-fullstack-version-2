package com.jobportal.backend.repository;

import com.jobportal.backend.entity.JobApplication;
import com.jobportal.backend.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<JobApplication, Long> {
    
    List<JobApplication> findByJobSeekerId(Long jobSeekerId);
    
    List<JobApplication> findByJobId(Long jobId);
    
    List<JobApplication> findByJobIdAndStatus(Long jobId, ApplicationStatus status);
    
    Optional<JobApplication> findByJobSeekerIdAndJobId(Long jobSeekerId, Long jobId);
    
    List<JobApplication> findByJobSeekerIdAndStatus(Long jobSeekerId, ApplicationStatus status);
    
    @Query("SELECT ja FROM JobApplication ja WHERE ja.job.employer.id = :employerId")
    List<JobApplication> findByEmployerId(@Param("employerId") Long employerId);
    
    @Query("SELECT ja FROM JobApplication ja WHERE ja.job.employer.id = :employerId AND ja.status = :status")
    List<JobApplication> findByEmployerIdAndStatus(
        @Param("employerId") Long employerId,
        @Param("status") ApplicationStatus status
    );
    
    Long countByJobId(Long jobId);
    
    Long countByJobSeekerId(Long jobSeekerId);
}