package br.com.subscription.domain.enums;

public enum SubscriptionStatus {
    ACTIVE,
    RENEW_BLOCKED,
    SUSPENDED,
    CANCELED;

    public boolean isActive() {
        return ACTIVE.equals(this);
    }
}
