package com.jobportal.backend.controller;

import com.jobportal.backend.dto.EmployerPaymentInitRequest;
import com.jobportal.backend.dto.PaymentInitRequest;
import com.jobportal.backend.dto.PaymentResponse;
import com.jobportal.backend.entity.Payment;
import com.jobportal.backend.entity.User;
import com.jobportal.backend.repository.UserRepository;
import com.jobportal.backend.service.ChapaPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {
    
    private final ChapaPaymentService chapaPaymentService;
    private final UserRepository userRepository;
    
    @PostMapping("/initialize")
    public ResponseEntity<?> initializePayment(
            @Valid @RequestBody PaymentInitRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        try {
            if (principal == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
            }

            User user = userRepository.findByEmail(principal.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found: " + principal.getUsername()));

            Payment payment = chapaPaymentService.initializePayment(user, request.getSubscriptionType());

            PaymentResponse response = new PaymentResponse();
            response.setId(payment.getId());
            response.setTransactionId(payment.getTransactionId());
            response.setChapaCheckoutUrl(payment.getChapaCheckoutUrl());
            response.setChapaReference(payment.getChapaReference());
            response.setSubscriptionType(payment.getSubscriptionType());
            response.setAmount(payment.getAmount());
            response.setCurrency(payment.getCurrency());
            response.setStatus(payment.getStatus());
            response.setStartedAt(payment.getStartedAt());
            response.setExpiresAt(payment.getExpiresAt());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/initialize-employer")
    public ResponseEntity<?> initializeEmployerPayment(@Valid @RequestBody EmployerPaymentInitRequest request) {
        try {
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found: " + request.getEmail()));

            if (!user.isEmployer()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Only employer accounts can initialize this payment"));
            }

            Payment payment = chapaPaymentService.initializePayment(user, request.getSubscriptionType());

            PaymentResponse response = new PaymentResponse();
            response.setId(payment.getId());
            response.setTransactionId(payment.getTransactionId());
            response.setChapaCheckoutUrl(payment.getChapaCheckoutUrl());
            response.setChapaReference(payment.getChapaReference());
            response.setSubscriptionType(payment.getSubscriptionType());
            response.setAmount(payment.getAmount());
            response.setCurrency(payment.getCurrency());
            response.setStatus(payment.getStatus());
            response.setStartedAt(payment.getStartedAt());
            response.setExpiresAt(payment.getExpiresAt());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/verify/{transactionId}")
    public ResponseEntity<?> verifyPayment(@PathVariable String transactionId) {
        try {
            Payment payment = chapaPaymentService.verifyPayment(transactionId);
            
            PaymentResponse response = new PaymentResponse();
            response.setId(payment.getId());
            response.setTransactionId(payment.getTransactionId());
            response.setChapaReference(payment.getChapaReference());
            response.setSubscriptionType(payment.getSubscriptionType());
            response.setAmount(payment.getAmount());
            response.setCurrency(payment.getCurrency());
            response.setStatus(payment.getStatus());
            response.setStartedAt(payment.getStartedAt());
            response.setCompletedAt(payment.getCompletedAt());
            response.setExpiresAt(payment.getExpiresAt());
            response.setFailureReason(payment.getFailureReason());
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/callback")
    public ResponseEntity<?> handlePaymentCallback(@RequestBody Map<String, Object> callbackData) {
        try {
            chapaPaymentService.handlePaymentCallback(callbackData);
            return ResponseEntity.ok(Map.of("message", "Callback processed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/subscription-plans")
    public ResponseEntity<?> getSubscriptionPlans() {
        Map<String, Object> plans = new HashMap<>();
        
        plans.put("monthly", Map.of(
                "name", "Monthly",
                "price", 20.00,
                "duration", 30,
                "features", Map.of(
                        "jobPostings", "10",
                        "featuredJobs", "2",
                        "candidateSearch", "Unlimited",
                        "support", "Email"
                )
        ));
        
        plans.put("quarterly", Map.of(
                "name", "Quarterly",
                "price", 79.00,
                "duration", 90,
                "features", Map.of(
                        "jobPostings", "30",
                        "featuredJobs", "6",
                        "candidateSearch", "Unlimited",
                        "support", "Priority Email"
                )
        ));
        
        plans.put("yearly", Map.of(
                "name", "Yearly",
                "price", 2999.00,
                "duration", 365,
                "features", Map.of(
                        "jobPostings", "Unlimited",
                        "featuredJobs", "20",
                        "candidateSearch", "Unlimited",
                        "support", "Phone + Email"
                )
        ));
        
        return ResponseEntity.ok(plans);
    }
}
