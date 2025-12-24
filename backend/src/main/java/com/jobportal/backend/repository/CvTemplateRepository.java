package com.jobportal.backend.repository;

import com.jobportal.backend.entity.CvTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CvTemplateRepository extends JpaRepository<CvTemplate, Long> {
    
    List<CvTemplate> findByIsActive(Boolean isActive);
    
    List<CvTemplate> findByCategory(String category);
    
    List<CvTemplate> findByIsActiveAndIsPremium(Boolean isActive, Boolean isPremium);
    
    List<CvTemplate> findByIsActiveAndCategory(Boolean isActive, String category);
    
    @Query("SELECT ct FROM CvTemplate ct WHERE ct.isActive = true AND (LOWER(ct.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(ct.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<CvTemplate> searchTemplates(@Param("keyword") String keyword);
    
    @Query("SELECT DISTINCT ct.category FROM CvTemplate ct WHERE ct.isActive = true AND ct.category IS NOT NULL")
    List<String> findAllCategories();
}