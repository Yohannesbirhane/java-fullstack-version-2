package com.jobportal.backend.repository;

import com.jobportal.backend.entity.Payment;
import com.jobportal.backend.enums.PaymentStatus;
import com.jobportal.backend.enums.SubscriptionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    Optional<Payment> findByTransactionId(String transactionId);
    
    Optional<Payment> findByChapaReference(String chapaReference);
    
    List<Payment> findByUserId(Long userId);
    
    List<Payment> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    @Query("SELECT p FROM Payment p WHERE p.user.id = :userId AND p.status = :status ORDER BY p.createdAt DESC")
    List<Payment> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") PaymentStatus status);
    
    @Query("SELECT p FROM Payment p WHERE p.user.id = :userId AND p.subscriptionType = :type AND p.status = 'SUCCESSFUL' ORDER BY p.createdAt DESC")
    List<Payment> findSuccessfulPaymentsByUserAndSubscriptionType(@Param("userId") Long userId, @Param("type") SubscriptionType type);
    
    @Query("SELECT p FROM Payment p WHERE p.status = 'PENDING' AND p.expiresAt < :now")
    List<Payment> findExpiredPayments(@Param("now") LocalDateTime now);
    
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.user.id = :userId AND p.status = 'SUCCESSFUL' AND p.subscriptionType = :type")
    Long countSuccessfulPaymentsByUserAndType(@Param("userId") Long userId, @Param("type") SubscriptionType type);
    
    boolean existsByTransactionId(String transactionId);
    
    boolean existsByChapaReference(String chapaReference);
    
    @Query("SELECT p FROM Payment p WHERE p.status = :status ORDER BY p.startedAt DESC")
    List<Payment> findByStatusOrderByStartedAtDesc(@Param("status") PaymentStatus status);
    
    @Query("SELECT p FROM Payment p ORDER BY p.startedAt DESC")
    List<Payment> findAllByOrderByStartedAtDesc();
    
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.status = :status")
    long countByStatus(@Param("status") PaymentStatus status);
}
