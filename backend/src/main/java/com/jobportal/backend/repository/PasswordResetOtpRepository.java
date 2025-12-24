package com.jobportal.backend.repository;

import com.jobportal.backend.entity.PasswordResetOtp;
import com.jobportal.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {
    
    Optional<PasswordResetOtp> findByOtpCodeAndIsUsedFalse(String otpCode);
    
    @Query("SELECT p FROM PasswordResetOtp p WHERE p.user = :user AND p.isUsed = false ORDER BY p.createdAt DESC")
    Optional<PasswordResetOtp> findLatestUnusedOtpForUser(User user);
    
    void deleteByUser(User user);
}
