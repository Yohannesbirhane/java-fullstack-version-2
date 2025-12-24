package com.jobportal.backend.entity;

import com.jobportal.backend.enums.JobType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Job {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;
    
    @NotBlank
    @Size(max = 200)
    @Column(nullable = false)
    private String title;
    
    @NotBlank
    @Size(max = 4000)
    @Column(nullable = false, length = 4000)
    private String description;
    
    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    private String location;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobType jobType;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal salaryMin;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal salaryMax;
    
    @Size(max = 50)
    private String salaryCurrency;
    
    @Size(max = 100)
    private String experienceLevel;
    
    @Size(max = 200)
    private String requiredSkills;
    
    @Size(max = 200)
    private String preferredSkills;
    
    @Size(max = 1000)
    private String benefits;
    
    @Column(name = "application_deadline")
    private LocalDate applicationDeadline;
    
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(name = "is_remote")
    private Boolean isRemote;
    
    @Column(name = "vacancies")
    private Integer vacancies;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_id", nullable = false)
    private User employer;
    
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    private List<JobApplication> applications = new ArrayList<>();
    
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    @ToString.Exclude
    private List<JobAlert> jobAlerts = new ArrayList<>();
}