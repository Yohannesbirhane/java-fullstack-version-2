package com.jobportal.backend.service;

import com.jobportal.backend.entity.Payment;
import com.jobportal.backend.entity.User;
import com.jobportal.backend.enums.PaymentStatus;
import com.jobportal.backend.enums.SubscriptionType;
import com.jobportal.backend.repository.PaymentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class ChapaPaymentService {
    
    private final PaymentRepository paymentRepository;
    private final WebClient.Builder webClientBuilder;
    private WebClient webClient;
    
    @Value("${chapa.api.url:https://api.chapa.co/v1}")
    private String chapaApiUrl;
    
    @Value("${chapa.secret.key:CHASECK_TEST-jDaH8cEcgNNT9uWMrj6fqxoNlwroHOKd}")
    private String chapaSecretKey;
    
    @Value("${chapa.merchant.id:1350199}")
    private String merchantId;
    
    @Value("${chapa.return.url:http://localhost:5173/payment/success}")
    private String returnUrl;
    
    @Value("${chapa.callback.url:http://localhost:8000/api/payment/callback}")
    private String callbackUrl;
    
    public ChapaPaymentService(PaymentRepository paymentRepository, WebClient.Builder webClientBuilder) {
        this.paymentRepository = paymentRepository;
        this.webClientBuilder = webClientBuilder;
    }

    @PostConstruct
    void initWebClient() {
        this.webClient = webClientBuilder
                .baseUrl(chapaApiUrl)
                .defaultHeader("Authorization", "Bearer " + chapaSecretKey)
                .build();
    }
    
    @Transactional
    public Payment initializePayment(@NonNull User user, @NonNull SubscriptionType subscriptionType) {
        // Generate unique transaction ID
        String transactionId = "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        
        // Create payment record
        Payment payment = Payment.builder()
                .transactionId(transactionId)
                .user(user)
                .subscriptionType(subscriptionType)
                .amount(BigDecimal.valueOf(subscriptionType.getPrice()))
                .status(PaymentStatus.PENDING)
                .startedAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(30)) // 30 minutes expiry
                .build();
        
        paymentRepository.save(payment);
        
        try {
            // Initialize payment with Chapa
            Map<String, Object> chapaRequest = createChapaPaymentRequest(payment, user);
            log.debug("Chapa initialize request tx_ref={}: {}", payment.getTransactionId(), chapaRequest);
            Map<String, Object> chapaResponse = callChapaApi(chapaRequest);
            log.debug("Chapa initialize response tx_ref={}: {}", payment.getTransactionId(), chapaResponse);
            Map<String, Object> data = getMap(chapaResponse, "data");
            
            // Update payment with Chapa details
            String checkoutUrl = getString(data, "checkout_url");
            if (checkoutUrl == null || checkoutUrl.isBlank()) {
                throw new RuntimeException("Chapa did not return checkout_url. Response=" + chapaResponse);
            }

            payment.setChapaCheckoutUrl(checkoutUrl);
            payment.setChapaReference(firstNonBlank(
                    getString(data, "reference"),
                    getString(data, "tx_ref"),
                    payment.getTransactionId()
            ));
            paymentRepository.save(payment);
            
            log.info("Payment initialized successfully: {}", transactionId);
            
        } catch (WebClientResponseException e) {
            log.error("Chapa API error initializing payment: {} body={}", transactionId, e.getResponseBodyAsString(), e);
            payment.markAsFailed("Chapa initialize failed: HTTP " + e.getStatusCode().value() + " " + e.getResponseBodyAsString());
            paymentRepository.save(payment);
            throw new RuntimeException("Failed to initialize payment: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            log.error("Failed to initialize payment: {}", transactionId, e);
            payment.markAsFailed("Payment initialization failed: " + e.getMessage());
            paymentRepository.save(payment);
            throw new RuntimeException("Failed to initialize payment", e);
        }
        
        return payment;
    }
    
    private Map<String, Object> createChapaPaymentRequest(Payment payment, User user) {
        Map<String, Object> request = new HashMap<>();
        request.put("amount", payment.getAmount());
        request.put("currency", payment.getCurrency());
        request.put("email", user.getEmail());
        request.put("first_name", user.getFirstName());
        request.put("last_name", user.getLastName());
        request.put("tx_ref", payment.getTransactionId());
        request.put("callback_url", callbackUrl);
        request.put("return_url", returnUrl + "?tx_ref=" + payment.getTransactionId());
        request.put("customization", Map.of(
                "title", "Job Portal",
                "description", payment.getSubscriptionType().getDisplayName() + " Subscription Plan"
        ));
        request.put("meta", Map.of(
                "user_id", user.getId(),
                "subscription_type", payment.getSubscriptionType().name()
        ));
        return request;
    }
    
    @SuppressWarnings("unchecked")
    private Map<String, Object> callChapaApi(@NonNull Map<String, Object> request) {
        Map<String, Object> response = webClient.post()
                .uri("/transaction/initialize")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .block(); // Block for simplicity in this example

        if (response == null) {
            throw new RuntimeException("Empty response from Chapa initialize");
        }
        return response;
    }
    
    @Transactional
    public Payment verifyPayment(@NonNull String transactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + transactionId));
        
        if (payment.isSuccessful()) {
            return payment; // Already verified
        }
        
        if (payment.isExpired()) {
            payment.markAsFailed("Payment expired");
            paymentRepository.save(payment);
            return payment;
        }
        
        try {
            // Verify payment with Chapa
            Map<String, Object> verification = verifyChapaPayment(transactionId);
            Map<String, Object> data = getMap(verification, "data");
            
            if (isPaymentSuccessful(data)) {
                payment.markAsSuccessful(
                        firstNonBlank(
                                getString(data, "reference"),
                                getString(data, "tx_ref"),
                                transactionId
                        ),
                        firstNonBlank(
                                getString(data, "payment_method"),
                                getString(data, "method")
                        )
                );
                log.info("Payment verified successfully: {}", transactionId);
            } else {
                payment.markAsFailed("Payment verification failed");
                log.warn("Payment verification failed: {}", transactionId);
            }
            
        } catch (Exception e) {
            log.error("Error verifying payment: {}", transactionId, e);
            payment.markAsFailed("Verification error: " + e.getMessage());
        }
        
        paymentRepository.save(payment);
        return payment;
    }
    
    @SuppressWarnings("unchecked")
    private Map<String, Object> verifyChapaPayment(String transactionId) {
        return webClient.get()
                .uri("/transaction/verify/" + transactionId)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
    
    private boolean isPaymentSuccessful(Map<String, Object> verificationData) {
        String status = getString(verificationData, "status");
        return "success".equalsIgnoreCase(status);
    }
    
    @Transactional
    public void handlePaymentCallback(@NonNull Map<String, Object> callbackData) {
        Map<String, Object> data = getMap(callbackData, "data");
        String transactionId = firstNonBlank(
                getString(callbackData, "tx_ref"),
                getString(data, "tx_ref")
        );
        String status = firstNonBlank(
                getString(callbackData, "status"),
                getString(data, "status")
        );

        if (transactionId == null || transactionId.isBlank()) {
            log.warn("Payment callback missing tx_ref: {}", callbackData);
            return;
        }
        
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElse(null);
        
        if (payment == null) {
            log.warn("Payment callback for unknown transaction: {}", transactionId);
            return;
        }
        
        if ("success".equalsIgnoreCase(status)) {
            payment.markAsSuccessful(
                    firstNonBlank(
                            getString(callbackData, "reference"),
                            getString(data, "reference"),
                            transactionId
                    ),
                    firstNonBlank(
                            getString(callbackData, "payment_method"),
                            getString(data, "payment_method"),
                            getString(data, "method")
                    )
            );
            log.info("Payment successful via callback: {}", transactionId);
        } else {
            payment.markAsFailed("Payment failed: " + status);
            log.warn("Payment failed via callback: {}", transactionId);
        }
        
        paymentRepository.save(payment);
    }
    
    @Transactional
    public void cleanupExpiredPayments() {
        List<Payment> expiredPayments = paymentRepository.findExpiredPayments(LocalDateTime.now());
        
        for (Payment payment : expiredPayments) {
            if (payment.isPending()) {
                payment.markAsFailed("Payment expired");
                paymentRepository.save(payment);
                log.info("Expired payment cleaned up: {}", payment.getTransactionId());
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> getMap(Map<String, Object> root, String key) {
        if (root == null) {
            return Map.of();
        }
        Object value = root.get(key);
        if (value instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        return Map.of();
    }

    private static String getString(Map<String, Object> root, String key) {
        if (root == null) {
            return null;
        }
        Object value = root.get(key);
        return value == null ? null : String.valueOf(value);
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return null;
    }
}
