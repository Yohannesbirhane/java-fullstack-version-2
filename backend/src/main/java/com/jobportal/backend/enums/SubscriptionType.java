package com.jobportal.backend.enums;

public enum SubscriptionType {
    MONTHLY("Monthly", 299.00, 30),
    QUARTERLY("Quarterly", 799.00, 90),
    YEARLY("Yearly", 2999.00, 365);
    
    private final String displayName;
    private final Double price;
    private final Integer durationDays;
    
    SubscriptionType(String displayName, Double price, Integer durationDays) {
        this.displayName = displayName;
        this.price = price;
        this.durationDays = durationDays;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public Double getPrice() {
        return price;
    }
    
    public Integer getDurationDays() {
        return durationDays;
    }
}
