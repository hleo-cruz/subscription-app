package br.com.subscription.service;

import br.com.subscription.domain.enums.SubscriptionStatus;
import br.com.subscription.domain.model.Plan;
import br.com.subscription.domain.model.Subscription;
import br.com.subscription.domain.model.User;
import br.com.subscription.infrastructure.repository.PlanRepository;
import br.com.subscription.infrastructure.repository.SubscriptionHistoryRepository;
import br.com.subscription.infrastructure.repository.SubscriptionRepository;
import br.com.subscription.infrastructure.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PlanRepository planRepository;
    @Mock
    private SubscriptionRepository subscriptionRepository;
    @Mock
    private SubscriptionHistoryRepository historyRepository;

    @InjectMocks
    private SubscriptionService subscriptionService;

    @Test
    void shouldCreateSubscriptionSuccessfully() {

        UUID userId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();

        User user = User.builder().id(userId).build();
        Plan plan = Plan.builder().id(planId).build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));
        when(subscriptionRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(subscriptionRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Subscription subscription =
                subscriptionService.createSubscription(userId, planId);

        assertNotNull(subscription);
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());

        verify(historyRepository).save(any());
    }

    @Test
    void shouldThrowExceptionWhenUserAlreadyHasActiveSubscription() {
        // given
        User user = user();
        Plan plan = plan();
        Subscription subscription = subscription(SubscriptionStatus.ACTIVE);

        when(userRepository.findById(user.getId()))
                .thenReturn(Optional.of(user));
        when(planRepository.findById(plan.getId()))
                .thenReturn(Optional.of(plan));
        when(subscriptionRepository.findByUserId(user.getId()))
                .thenReturn(Optional.ofNullable(subscription));

        // when / then
        assertThrows(
                IllegalStateException.class,
                () -> subscriptionService.createSubscription(user.getId(), plan.getId())
        );

        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        UUID userId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> subscriptionService.createSubscription(userId, planId)
        );
    }

    @Test
    void shouldCancelSubscriptionSuccessfully() {
        // given
        Subscription subscription = subscription(SubscriptionStatus.RENEW_BLOCKED);

        when(subscriptionRepository.findById(subscription.getId()))
                .thenReturn(Optional.of(subscription));
        when(subscriptionRepository.save(any())).thenReturn(subscription);

        // when
        subscriptionService.cancelSubscription(subscription.getId());

        // then
        assertEquals(SubscriptionStatus.CANCELED, subscription.getStatus());
        verify(subscriptionRepository).save(subscription);
    }

    @Test
    void shouldMartToCancelSubscriptionSuccessfully() {
        // given
        Subscription subscription = subscription(SubscriptionStatus.ACTIVE);

        when(subscriptionRepository.findById(subscription.getId()))
                .thenReturn(Optional.of(subscription));
        when(subscriptionRepository.save(any())).thenReturn(subscription);

        // when
        subscriptionService.markToCancel(subscription.getId());

        // then
        assertEquals(SubscriptionStatus.RENEW_BLOCKED, subscription.getStatus());
        verify(subscriptionRepository).save(subscription);
    }

    @Test
    void shouldNotCancelSubscriptionAlreadyCancelled() {
        Subscription subscription = subscription(SubscriptionStatus.CANCELED);
        subscription.setStatus(SubscriptionStatus.CANCELED);

        when(subscriptionRepository.findById(subscription.getId()))
                .thenReturn(Optional.of(subscription));

        assertThrows(
                IllegalStateException.class,
                () -> subscriptionService.cancelSubscription(subscription.getId())
        );
    }

    // -------- factories --------

    private User user() {
        return User.builder()
                .id(UUID.randomUUID())
                .name("User Test")
                .email("user@test.com")
                .document("12345678900")
                .age(30)
                .build();
    }

    private Plan plan() {
        return Plan.builder()
                .id(UUID.randomUUID())
                .description("PREMIUM")
                .build();
    }

    private Subscription subscription(SubscriptionStatus status) {
        return Subscription.builder()
                .id(UUID.randomUUID())
                .status(status)
                .build();
    }
}
