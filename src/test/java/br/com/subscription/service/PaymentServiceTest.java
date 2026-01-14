package br.com.subscription.service;

import br.com.subscription.domain.model.Subscription;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {

    private final PaymentService paymentService = new PaymentService();

    @Test
    void shouldReturnTrueWhenConfiguredPair() {
        Subscription subscription = Subscription.builder().retryCount(2).build();
        boolean result = paymentService.charge(subscription);
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenConfiguredOdd() {
        Subscription subscription = Subscription.builder().retryCount(1).build();
        boolean result = paymentService.charge(subscription);
        assertFalse(result);
    }
}
