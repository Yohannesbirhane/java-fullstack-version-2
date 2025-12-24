package com.jobportal.backend.controller;

import com.jobportal.backend.entity.Payment;
import com.jobportal.backend.enums.PaymentStatus;
import com.jobportal.backend.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/payments")
@RequiredArgsConstructor
public class AdminPaymentController {
    
    private final PaymentRepository paymentRepository;
    
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<Payment> allPendingPayments = paymentRepository.findByStatusOrderByStartedAtDesc(PaymentStatus.PENDING);
        
        // Manual pagination for the list
        int start = page * size;
        int end = Math.min(start + size, allPendingPayments.size());
        List<Payment> paginatedPayments = allPendingPayments.subList(start, end);
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", paginatedPayments);
        response.put("totalElements", allPendingPayments.size());
        response.put("totalPages", (int) Math.ceil((double) allPendingPayments.size() / size));
        response.put("size", size);
        response.put("number", page);
        response.put("first", page == 0);
        response.put("last", end >= allPendingPayments.size());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/all")
    public ResponseEntity<?> getAllPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<Payment> allPayments = paymentRepository.findAllByOrderByStartedAtDesc();
        
        // Manual pagination for the list
        int start = page * size;
        int end = Math.min(start + size, allPayments.size());
        List<Payment> paginatedPayments = allPayments.subList(start, end);
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", paginatedPayments);
        response.put("totalElements", allPayments.size());
        response.put("totalPages", (int) Math.ceil((double) allPayments.size() / size));
        response.put("size", size);
        response.put("number", page);
        response.put("first", page == 0);
        response.put("last", end >= allPayments.size());
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{paymentId}/approve")
    public ResponseEntity<?> approvePayment(
            @PathVariable Long paymentId,
            @AuthenticationPrincipal UserDetails adminUser) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
        
        if (payment.getStatus() != PaymentStatus.PENDING) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Payment is not in pending status",
                "currentStatus", payment.getStatus()
            ));
        }
        
        // Approve the payment
        payment.markAsSuccessful(
            "ADMIN_APPROVED_" + System.currentTimeMillis(),
            "Admin Approved"
        );
        
        paymentRepository.save(payment);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Payment approved successfully");
        response.put("paymentId", payment.getId());
        response.put("transactionId", payment.getTransactionId());
        response.put("status", payment.getStatus());
        response.put("approvedBy", adminUser != null ? adminUser.getUsername() : null);
        response.put("approvedAt", payment.getCompletedAt());
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{paymentId}/reject")
    public ResponseEntity<?> rejectPayment(
            @PathVariable Long paymentId,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserDetails adminUser) {
        
        String reason = request.getOrDefault("reason", "Payment rejected by admin");
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
        
        if (payment.getStatus() != PaymentStatus.PENDING) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Payment is not in pending status",
                "currentStatus", payment.getStatus()
            ));
        }
        
        // Reject the payment
        payment.markAsFailed(reason);
        paymentRepository.save(payment);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Payment rejected successfully");
        response.put("paymentId", payment.getId());
        response.put("transactionId", payment.getTransactionId());
        response.put("status", payment.getStatus());
        response.put("rejectedBy", adminUser != null ? adminUser.getUsername() : null);
        response.put("rejectedAt", payment.getCompletedAt());
        response.put("rejectionReason", reason);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getPaymentStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long pendingCount = paymentRepository.countByStatus(PaymentStatus.PENDING);
        long successfulCount = paymentRepository.countByStatus(PaymentStatus.SUCCESSFUL);
        long failedCount = paymentRepository.countByStatus(PaymentStatus.FAILED);
        long expiredCount = paymentRepository.countByStatus(PaymentStatus.EXPIRED);
        
        stats.put("pending", pendingCount);
        stats.put("successful", successfulCount);
        stats.put("failed", failedCount);
        stats.put("expired", expiredCount);
        stats.put("total", pendingCount + successfulCount + failedCount + expiredCount);
        
        return ResponseEntity.ok(stats);
    }
}
