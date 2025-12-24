package com.jobportal.backend.repository;

import com.jobportal.backend.entity.JobAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobAlertRepository extends JpaRepository<JobAlert, Long> {
    
    List<JobAlert> findByUserId(Long userId);
    
    List<JobAlert> findByUserIdAndIsActive(Long userId, Boolean isActive);
    
    Optional<JobAlert> findByIdAndUserId(Long id, Long userId);
    
    List<JobAlert> findByIsActiveAndAlertFrequency(Boolean isActive, String alertFrequency);
}