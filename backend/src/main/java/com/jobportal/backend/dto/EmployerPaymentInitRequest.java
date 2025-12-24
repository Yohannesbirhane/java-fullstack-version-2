package com.jobportal.backend.dto;

import com.jobportal.backend.enums.SubscriptionType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class EmployerPaymentInitRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotNull(message = "Subscription type is required")
    private SubscriptionType subscriptionType;

    public EmployerPaymentInitRequest() {}

    public EmployerPaymentInitRequest(String email, SubscriptionType subscriptionType) {
        this.email = email;
        this.subscriptionType = subscriptionType;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public SubscriptionType getSubscriptionType() {
        return subscriptionType;
    }

    public void setSubscriptionType(SubscriptionType subscriptionType) {
        this.subscriptionType = subscriptionType;
    }
}
