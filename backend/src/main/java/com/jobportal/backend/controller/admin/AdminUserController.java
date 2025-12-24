package com.jobportal.backend.controller.admin;

import com.jobportal.backend.entity.User;
import com.jobportal.backend.enums.PaymentStatus;
import com.jobportal.backend.repository.PaymentRepository;
import com.jobportal.backend.repository.UserRepository;
import com.jobportal.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    
    private final UserRepository userRepository;
    private final UserService userService;
    private final PaymentRepository paymentRepository;
    
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
        List<User> users = userRepository.findAll();
        
        List<Map<String, Object>> response = users.stream()
                .map(this::mapUserToAdminResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return ResponseEntity.ok(mapUserToAdminResponse(user));
    }
    
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getAdminProfile() {
        // Admin can view their own profile via regular user endpoint
        return ResponseEntity.ok(userService.getUserProfile());
    }
    
    @PutMapping("/{id}/approve")
    public ResponseEntity<Void> approveEmployer(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!user.isEmployer()) {
            throw new RuntimeException("Only employer accounts can be approved");
        }

        boolean hasSuccessfulPayment = !paymentRepository.findByUserIdAndStatus(user.getId(), PaymentStatus.SUCCESSFUL).isEmpty();
        if (!hasSuccessfulPayment) {
            throw new RuntimeException("Employer must complete payment before approval");
        }
        
        user.setIsApproved(true);
        userRepository.save(user);
        
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setIsActive(false);
        userRepository.save(user);
        
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/{id}/activate")
    public ResponseEntity<Void> activateUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setIsActive(true);
        userRepository.save(user);
        
        return ResponseEntity.ok().build();
    }
    
    private Map<String, Object> mapUserToAdminResponse(User user) {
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
        response.put("isActive", user.getIsActive());
        response.put("isApproved", user.getIsApproved());
        response.put("createdAt", user.getCreatedAt());
        response.put("updatedAt", user.getUpdatedAt());
        
        if (user.isEmployer()) {
            response.put("companyName", user.getCompanyName());
            response.put("companyDescription", user.getCompanyDescription());
            response.put("companyWebsite", user.getCompanyWebsite());
            response.put("companyIndustry", user.getCompanyIndustry());

            boolean hasSuccessfulPayment = !paymentRepository.findByUserIdAndStatus(user.getId(), PaymentStatus.SUCCESSFUL).isEmpty();
            response.put("hasSuccessfulPayment", hasSuccessfulPayment);
        }
        
        return response;
    }
}