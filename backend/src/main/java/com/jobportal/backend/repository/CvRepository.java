package com.jobportal.backend.repository;

import com.jobportal.backend.entity.Cv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CvRepository extends JpaRepository<Cv, Long> {
    
    List<Cv> findByUserId(Long userId);
    
    List<Cv> findByUserIdAndIsActive(Long userId, Boolean isActive);
    
    Optional<Cv> findByUserIdAndIsDefault(Long userId, Boolean isDefault);

    Optional<Cv> findByUserIdAndIsDefaultAndIsActiveAndIsUploadedCv(Long userId, Boolean isDefault, Boolean isActive, Boolean isUploadedCv);
    
    Optional<Cv> findByIdAndUserId(Long id, Long userId);
    
    List<Cv> findByUserIdAndIsUploadedCv(Long userId, Boolean isUploadedCv);
    
    Long countByUserId(Long userId);
}