package br.com.subscription.service;

import br.com.subscription.domain.enums.SubscriptionStatus;
import br.com.subscription.domain.model.Subscription;
import br.com.subscription.domain.model.SubscriptionHistory;
import br.com.subscription.infrastructure.repository.SubscriptionHistoryRepository;
import br.com.subscription.infrastructure.repository.SubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RenewalServiceTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private PaymentService paymentService;

    @Mock
    private SubscriptionHistoryRepository subscriptionHistoryRepository;

    @Mock
    private SubscriptionService subscriptionService;

    @InjectMocks
    private RenewalService renewalService;

    @Test
    void shouldRenewSubscriptionSuccessfully() {
        // given
        Subscription subscription = activeSubscription();
        when(subscriptionRepository.findById(subscription.getId())).thenReturn(Optional.of(subscription));
        when(paymentService.charge(subscription)).thenReturn(true);

        // when
        renewalService.renew(subscription.getId());

        // then
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
        assertEquals(0, subscription.getRetryCount());
        assertTrue(subscription.getExpirationDate().isAfter(LocalDate.now()));

        verify(subscriptionRepository).save(any(Subscription.class));
        verify(subscriptionHistoryRepository).save(any(SubscriptionHistory.class));
    }

    @Test
    void shouldIncrementRetryWhenPaymentFails() {
        // given
        Subscription subscription = activeSubscription();
        when(subscriptionRepository.findById(subscription.getId())).thenReturn(Optional.of(subscription));
        when(paymentService.charge(subscription)).thenReturn(false);

        // when
        renewalService.renew(subscription.getId());

        // then
        assertEquals(1, subscription.getRetryCount());
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());

        verify(subscriptionRepository).save(subscription);
    }

    @Test
    void shouldSuspendSubscriptionAfterThreeFailures() {
        // given
        Subscription subscription = activeSubscription();
        subscription.setRetryCount(2);

        when(subscriptionRepository.findById(subscription.getId())).thenReturn(Optional.of(subscription));
        when(paymentService.charge(subscription)).thenReturn(false);

        // when
        renewalService.renew(subscription.getId());

        // then
        assertEquals(3, subscription.getRetryCount());
        assertEquals(SubscriptionStatus.SUSPENDED, subscription.getStatus());

        verify(subscriptionRepository).save(subscription);
        verify(subscriptionHistoryRepository).save(any(SubscriptionHistory.class));
    }

    // -------- factory --------

    private Subscription activeSubscription() {
        return Subscription.builder()
                .id(UUID.randomUUID())
                .status(SubscriptionStatus.ACTIVE)
                .retryCount(0)
                .expirationDate(LocalDate.now())
                .build();
    }
}
