package com.jobportal.backend.service;

import com.jobportal.backend.dto.LoginRequest;
import com.jobportal.backend.dto.RegisterRequest;
import com.jobportal.backend.entity.User;
import com.jobportal.backend.entity.PasswordResetOtp;
import com.jobportal.backend.enums.UserRole;
import com.jobportal.backend.repository.UserRepository;
import com.jobportal.backend.repository.PasswordResetOtpRepository;
import com.jobportal.backend.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordResetOtpRepository otpRepository;
    private final EmailService emailService;
    
    @Transactional
    public Map<String, Object> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }
        
        UserRole role = request.getRole() != null ? request.getRole() : UserRole.EMPLOYER;
        
        // Employers need admin approval
        Boolean isApproved = (role == UserRole.EMPLOYER) ? false : true;
        
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .phone(request.getPhone())
                .companyName(request.getCompanyName())
                .companyIndustry(request.getCompanyIndustry())
                .isApproved(isApproved)
                .isActive(true)
                .build();
        
        userRepository.save(user);
        
        // Generate JWT token
        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().name());
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", mapUserToResponse(user));
        
        return response;
    }
    
    public Map<String, Object> login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getEmail(),
                    request.getPassword()
                )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            if (!user.getIsActive()) {
                throw new RuntimeException("Account is deactivated");
            }
            
            // Only check approval for employers
            if (user.getRole() == UserRole.EMPLOYER && Boolean.FALSE.equals(user.getIsApproved())) {
                throw new RuntimeException("Employer account pending approval");
            }
            
            String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().name());
            
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("user", mapUserToResponse(user));
            
            return response;
        } catch (Exception e) {
            throw new RuntimeException("Invalid email or password");
        }
    }
    
    private Map<String, Object> mapUserToResponse(User user) {
        Map<String, Object> userResponse = new HashMap<>();
        userResponse.put("id", user.getId());
        userResponse.put("firstName", user.getFirstName());
        userResponse.put("lastName", user.getLastName());
        userResponse.put("email", user.getEmail());
        userResponse.put("role", user.getRole());
        userResponse.put("phone", user.getPhone());
        userResponse.put("companyName", user.getCompanyName());
        userResponse.put("companyIndustry", user.getCompanyIndustry());
        userResponse.put("isApproved", user.getIsApproved());
        userResponse.put("isActive", user.getIsActive());
        userResponse.put("createdAt", user.getCreatedAt());
        return userResponse;
    }
    
    @Transactional
    public void sendPasswordResetOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found with this email"));
        
        if (!user.getIsActive()) {
            throw new RuntimeException("Account is deactivated");
        }
        
        // Clean up any existing OTPs for this user
        otpRepository.deleteByUser(user);
        
        // Generate 6-digit OTP
        String otpCode = String.format("%06d", new Random().nextInt(1000000));
        
        // Create and save OTP
        PasswordResetOtp otp = PasswordResetOtp.builder()
                .user(user)
                .otpCode(otpCode)
                .isUsed(false)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .build();
        
        otpRepository.save(otp);
        
        // Send email
        emailService.sendPasswordResetOtp(email, otpCode, user.getFirstName());
    }
    
    @Transactional
    public boolean verifyOtp(String email, String otpCode) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found with this email"));
        
        return otpRepository.findByOtpCodeAndIsUsedFalse(otpCode)
                .map(otp -> {
                    if (!otp.getUser().getId().equals(user.getId())) {
                        return false;
                    }
                    
                    if (otp.isExpired()) {
                        return false;
                    }
                    
                    return true;
                })
                .orElse(false);
    }
    
    @Transactional
    public void resetPassword(String email, String otpCode, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No account found with this email"));
        
        PasswordResetOtp otp = otpRepository.findByOtpCodeAndIsUsedFalse(otpCode)
                .orElseThrow(() -> new RuntimeException("Invalid or expired OTP"));
        
        if (!otp.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Invalid OTP");
        }
        
        if (otp.isExpired()) {
            throw new RuntimeException("OTP has expired");
        }
        
        // Update password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        // Mark OTP as used
        otp.setIsUsed(true);
        otpRepository.save(otp);
        
        // Clean up any other OTPs for this user
        otpRepository.deleteByUser(user);
    }
}