package com.jobportal.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

// \033[35m Magenta: Service annotation color
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    // \033[33m Yellow: Field declaration color
    private final JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    // \033[36m Cyan: Method declaration color
    public void sendPasswordResetOtp(String toEmail, String otpCode, String firstName) {
        try {
            // \033[32m Green: Object creation color
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Password Reset Code - EthioCareer");
            
            // \033[34m Blue: String variable color
            String emailBody = String.format(
                "Hello %s,\n\n" +
                "You requested a password reset for your EthioCareer account.\n\n" +
                "Your 6-digit verification code is: %s\n\n" +
                "This code will expire in 10 minutes.\n\n" +
                "If you didn't request this password reset, please ignore this email.\n\n" +
                "Best regards,\n" +
                "EthioCareer Team",
                firstName, otpCode
            );
            
            message.setText(emailBody);
            
            // \033[33m Yellow: Method call color
            mailSender.send(message);
            log.info("Password reset OTP sent successfully to: {}", toEmail);
        } catch (Exception e) {
            // \033[31m Red: Error handling color
            log.error("Failed to send password reset OTP to: {}", toEmail, e);
            throw new RuntimeException("Failed to send email. Please try again later.");
        }
    }
}