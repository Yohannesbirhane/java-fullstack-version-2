package com.jobportal.backend.repository;

import com.jobportal.backend.entity.Job;
import com.jobportal.backend.enums.JobType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    
    List<Job> findByEmployerId(Long employerId);
    
    List<Job> findByEmployerIdAndIsActive(Long employerId, Boolean isActive);
    
    List<Job> findByIsActive(Boolean isActive);
    
    List<Job> findByJobType(JobType jobType);
    
    List<Job> findByLocationContainingIgnoreCase(String location);
    
    List<Job> findByIsRemote(Boolean isRemote);
    
    @Query("SELECT j FROM Job j WHERE j.isActive = true AND j.applicationDeadline >= :currentDate")
    List<Job> findActiveJobsWithValidDeadline(@Param("currentDate") LocalDate currentDate);
    
    @Query("SELECT j FROM Job j WHERE " +
           "(LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.requiredSkills) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "j.isActive = true")
    List<Job> searchJobs(@Param("keyword") String keyword);
    
Page<Job> findByIsActive(Boolean isActive, Pageable pageable);

@Query("SELECT j FROM Job j WHERE " +
       "(LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
       "LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
       "LOWER(j.requiredSkills) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
       "j.isActive = true")
Page<Job> searchJobs(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT j FROM Job j WHERE " +
           "j.isActive = true AND " +
           "(:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:jobType IS NULL OR j.jobType = :jobType) AND " +
           "(:minSalary IS NULL OR j.salaryMin >= :minSalary) AND " +
           "(:maxSalary IS NULL OR j.salaryMax <= :maxSalary)")
    List<Job> filterJobs(
        @Param("location") String location,
        @Param("jobType") JobType jobType,
        @Param("minSalary") Double minSalary,
        @Param("maxSalary") Double maxSalary
    );
}