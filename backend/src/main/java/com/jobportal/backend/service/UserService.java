package com.jobportal.backend.service;

import com.jobportal.backend.entity.User;
import com.jobportal.backend.enums.UserRole;
import com.jobportal.backend.repository.CvRepository;
import com.jobportal.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CvRepository cvRepository;
    
    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    @Transactional
    public Map<String, Object> updateProfile(Map<String, Object> updates) {
        User currentUser = getCurrentUser();
        
        if (updates.containsKey("firstName")) {
            currentUser.setFirstName((String) updates.get("firstName"));
        }
        if (updates.containsKey("lastName")) {
            currentUser.setLastName((String) updates.get("lastName"));
        }
        if (updates.containsKey("phone")) {
            currentUser.setPhone((String) updates.get("phone"));
        }
        if (updates.containsKey("address")) {
            currentUser.setAddress((String) updates.get("address"));
        }
        if (updates.containsKey("city")) {
            currentUser.setCity((String) updates.get("city"));
        }
        if (updates.containsKey("country")) {
            currentUser.setCountry((String) updates.get("country"));
        }
        if (updates.containsKey("bio")) {
            currentUser.setBio((String) updates.get("bio"));
        }
        
        // Company-specific fields for employers
        if (currentUser.isEmployer()) {
            if (updates.containsKey("companyDescription")) {
                currentUser.setCompanyDescription((String) updates.get("companyDescription"));
            }
            if (updates.containsKey("companyWebsite")) {
                currentUser.setCompanyWebsite((String) updates.get("companyWebsite"));
            }
            if (updates.containsKey("companyIndustry")) {
                currentUser.setCompanyIndustry((String) updates.get("companyIndustry"));
            }
        }
        
        userRepository.save(currentUser);
        return mapUserToProfileResponse(currentUser);
    }
    
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        User currentUser = getCurrentUser();
        
        if (!passwordEncoder.matches(oldPassword, currentUser.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        
        currentUser.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(currentUser);
    }
    
    @Transactional
    public void deactivateAccount() {
        User currentUser = getCurrentUser();
        currentUser.setIsActive(false);
        userRepository.save(currentUser);
    }
    
    public Map<String, Object> getUserProfile() {
        User user = getCurrentUser();
        return mapUserToProfileResponse(user);
    }
    
    // NEW DASHBOARD METHODS ADDED HERE
    public Map<String, Long> getSystemStatistics() {
        User currentUser = getCurrentUser();
        
        if (!currentUser.isAdmin()) {
            throw new RuntimeException("Only admins can view system statistics");
        }
        
        Map<String, Long> stats = new HashMap<>();
        
        // User statistics
        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", (long) userRepository.findByIsActive(true).size());
        stats.put("jobSeekers", (long) userRepository.findByRole(UserRole.JOB_SEEKER).size());
        stats.put("employers", (long) userRepository.findByRole(UserRole.EMPLOYER).size());
        stats.put("admins", (long) userRepository.findByRole(UserRole.ADMIN).size());
        
        return stats;
    }
    
    public int getProfileCompleteness() {
        User currentUser = getCurrentUser();
        int totalFields = 10;
        int completedFields = 0;
        
        if (currentUser.getFirstName() != null && !currentUser.getFirstName().trim().isEmpty()) completedFields++;
        if (currentUser.getLastName() != null && !currentUser.getLastName().trim().isEmpty()) completedFields++;
        if (currentUser.getPhone() != null && !currentUser.getPhone().trim().isEmpty()) completedFields++;
        if (currentUser.getAddress() != null && !currentUser.getAddress().trim().isEmpty()) completedFields++;
        if (currentUser.getCity() != null && !currentUser.getCity().trim().isEmpty()) completedFields++;
        if (currentUser.getCountry() != null && !currentUser.getCountry().trim().isEmpty()) completedFields++;
        if (currentUser.getBio() != null && !currentUser.getBio().trim().isEmpty()) completedFields++;
        
        // For employers, check company fields
        if (currentUser.isEmployer()) {
            if (currentUser.getCompanyName() != null && !currentUser.getCompanyName().trim().isEmpty()) completedFields++;
            if (currentUser.getCompanyDescription() != null && !currentUser.getCompanyDescription().trim().isEmpty()) completedFields++;
        }
        
        // For job seekers, check if they have at least one CV
        if (currentUser.isJobSeeker()) {
            long cvCount = cvRepository.countByUserId(currentUser.getId());
            if (cvCount > 0) completedFields++;
        }
        
        return (int) ((completedFields / (double) totalFields) * 100);
    }
    
    public Map<String, Long> getGrowthStatistics(int days) {
        User currentUser = getCurrentUser();
        
        if (!currentUser.isAdmin()) {
            throw new RuntimeException("Only admins can view growth statistics");
        }
        
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        
        Map<String, Long> growth = new HashMap<>();
        
        // New users in last X days
        long newUsers = userRepository.findAll().stream()
                .filter(user -> user.getCreatedAt().isAfter(startDate))
                .count();
        growth.put("newUsers", newUsers);
        
        // New employers
        long newEmployers = userRepository.findByRole(UserRole.EMPLOYER).stream()
                .filter(employer -> employer.getCreatedAt().isAfter(startDate))
                .count();
        growth.put("newEmployers", newEmployers);
        
        return growth;
    }
    
    public Long getPendingApprovalsCount() {
        return (long) userRepository.findByRoleAndIsApproved(UserRole.EMPLOYER, false).size();
    }
    // END OF NEW DASHBOARD METHODS
    
    private Map<String, Object> mapUserToProfileResponse(User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("firstName", user.getFirstName());
        response.put("lastName", user.getLastName());
        response.put("email", user.getEmail());
        response.put("role", user.getRole());
        response.put("phone", user.getPhone());
        response.put("address", user.getAddress());
        response.put("city", user.getCity());
        response.put("country", user.getCountry());
        response.put("bio", user.getBio());
        response.put("profilePicture", user.getProfilePicture());
        response.put("isActive", user.getIsActive());
        response.put("createdAt", user.getCreatedAt());
        response.put("updatedAt", user.getUpdatedAt());
        
        if (user.isEmployer()) {
            response.put("companyName", user.getCompanyName());
            response.put("companyDescription", user.getCompanyDescription());
            response.put("companyWebsite", user.getCompanyWebsite());
            response.put("companyIndustry", user.getCompanyIndustry());
            response.put("isApproved", user.getIsApproved());
        }
        
        return response;
    }
}