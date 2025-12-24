package com.jobportal.backend.config;

import com.jobportal.backend.entity.CvTemplate;
import com.jobportal.backend.entity.User;
import com.jobportal.backend.enums.UserRole;
import com.jobportal.backend.repository.CvTemplateRepository;
import com.jobportal.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CvTemplateRepository cvTemplateRepository;
    
    @Override
    public void run(String... args) throws Exception {
        createAdminUser();
        createSampleEmployer();
        createSampleJobSeeker();
        createSampleCvTemplates();
    }
    
    private void createAdminUser() {
        if (!userRepository.existsByEmail("admin@jobportal.com")) {
            User admin = User.builder()
                    .firstName("Admin")
                    .lastName("User")
                    .email("admin@jobportal.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(UserRole.ADMIN)
                    .isActive(true)
                    .isApproved(true)
                    .build();
            userRepository.save(admin);
            log.info("Admin user created: admin@jobportal.com / admin123");
        }
    }
    
    private void createSampleEmployer() {
        if (!userRepository.existsByEmail("employer@company.com")) {
            User employer = User.builder()
                    .firstName("John")
                    .lastName("Employer")
                    .email("employer@company.com")
                    .password(passwordEncoder.encode("employer123"))
                    .role(UserRole.EMPLOYER)
                    .companyName("Tech Solutions Inc")
                    .companyIndustry("Technology")
                    .isActive(true)
                    .isApproved(true)
                    .build();
            userRepository.save(employer);
            log.info("Sample employer created: employer@company.com / employer123");
        }
    }
    
    private void createSampleJobSeeker() {
        if (!userRepository.existsByEmail("seeker@example.com")) {
            User seeker = User.builder()
                    .firstName("Jane")
                    .lastName("Seeker")
                    .email("seeker@example.com")
                    .password(passwordEncoder.encode("seeker123"))
                    .role(UserRole.JOB_SEEKER)
                    .isActive(true)
                    .isApproved(true)
                    .build();
            userRepository.save(seeker);
            log.info("Sample job seeker created: seeker@example.com / seeker123");
        }
    }
    
    // NEW METHOD ADDED HERE
    private void createSampleCvTemplates() {
        if (cvTemplateRepository.count() == 0) {
            log.info("Creating sample CV templates...");
            
            User admin = userRepository.findByEmail("admin@jobportal.com")
                    .orElseThrow(() -> new RuntimeException("Admin user not found"));
            
            // Template 1: Modern Professional
            CvTemplate template1 = CvTemplate.builder()
                    .name("Modern Professional")
                    .description("Clean and professional CV template for corporate jobs")
                    .category("Professional")
                    .htmlContent("<div class='cv'><h1>{{fullName}}</h1><p>{{email}} | {{phone}}</p><hr><h2>Summary</h2><p>{{summary}}</p><h2>Experience</h2><p>{{experience}}</p><h2>Education</h2><p>{{education}}</p><h2>Skills</h2><p>{{skills}}</p></div>")
                    .cssContent(".cv { font-family: Arial, sans-serif; max-width: 800px; margin: 0 auto; padding: 20px; } h1 { color: #333; } h2 { color: #666; border-bottom: 2px solid #eee; padding-bottom: 5px; }")
                    .isActive(true)
                    .isPremium(false)
                    .createdBy(admin)
                    .build();
            cvTemplateRepository.save(template1);
            
            // Template 2: Creative Design
            CvTemplate template2 = CvTemplate.builder()
                    .name("Creative Design")
                    .description("Modern design template for creative professionals")
                    .category("Creative")
                    .htmlContent("<div class='creative-cv'><div class='header'><h1>{{fullName}}</h1><p class='title'>Professional Profile</p></div><div class='content'><div class='section'><h2>About Me</h2><p>{{summary}}</p></div><div class='section'><h2>Work Experience</h2><p>{{experience}}</p></div><div class='section'><h2>Skills & Expertise</h2><p>{{skills}}</p></div></div></div>")
                    .cssContent(".creative-cv { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; max-width: 900px; margin: 0 auto; background: #f9f9f9; padding: 30px; } .header { background: #2c3e50; color: white; padding: 30px; text-align: center; } .title { font-size: 18px; opacity: 0.8; } .section { margin: 20px 0; padding: 15px; background: white; border-radius: 5px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }")
                    .isActive(true)
                    .isPremium(true)
                    .createdBy(admin)
                    .build();
            cvTemplateRepository.save(template2);
            
            // Template 3: Minimalist
            CvTemplate template3 = CvTemplate.builder()
                    .name("Minimalist")
                    .description("Simple and clean template for any profession")
                    .category("General")
                    .htmlContent("<div class='minimal-cv'><h1>{{fullName}}</h1><div class='contact'>{{email}} | {{phone}} | {{address}}</div><div class='section'><h2>PROFILE</h2><p>{{summary}}</p></div><div class='section'><h2>EXPERIENCE</h2><p>{{experience}}</p></div><div class='section'><h2>EDUCATION</h2><p>{{education}}</p></div><div class='section'><h2>SKILLS</h2><p>{{skills}}</p></div></div>")
                    .cssContent(".minimal-cv { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; max-width: 700px; margin: 0 auto; line-height: 1.6; } .contact { color: #666; margin-bottom: 30px; } .section { margin-bottom: 25px; } h1 { font-weight: 300; font-size: 36px; margin-bottom: 10px; } h2 { font-weight: 400; font-size: 18px; text-transform: uppercase; letter-spacing: 1px; color: #333; border-bottom: 1px solid #eee; padding-bottom: 5px; }")
                    .isActive(true)
                    .isPremium(false)
                    .createdBy(admin)
                    .build();
            cvTemplateRepository.save(template3);
            
            log.info("Created {} CV templates", cvTemplateRepository.count());
        }
    }
    // END OF NEW METHOD
}