package com.jobportal.backend.controller;

import com.jobportal.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile() {
        Map<String, Object> profile = userService.getUserProfile();
        return ResponseEntity.ok(profile);
    }
    
    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody Map<String, Object> updates) {
        Map<String, Object> updatedProfile = userService.updateProfile(updates);
        return ResponseEntity.ok(updatedProfile);
    }
    
    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(@RequestBody Map<String, String> passwordData) {
        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");
        
        if (oldPassword == null || newPassword == null) {
            return ResponseEntity.badRequest().build();
        }
        
        userService.changePassword(oldPassword, newPassword);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/deactivate")
    public ResponseEntity<Void> deactivateAccount() {
        userService.deactivateAccount();
        return ResponseEntity.ok().build();
    }
}