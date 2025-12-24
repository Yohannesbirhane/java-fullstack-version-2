package com.jobportal.backend.dto;

import com.jobportal.backend.enums.SubscriptionType;
import jakarta.validation.constraints.NotNull;

public class PaymentInitRequest {
    @NotNull(message = "Subscription type is required")
    private SubscriptionType subscriptionType;
    
    public PaymentInitRequest() {}
    
    public PaymentInitRequest(SubscriptionType subscriptionType) {
        this.subscriptionType = subscriptionType;
    }
    
    public SubscriptionType getSubscriptionType() {
        return subscriptionType;
    }
    
    public void setSubscriptionType(SubscriptionType subscriptionType) {
        this.subscriptionType = subscriptionType;
    }
}
