package br.com.subscription.consumer;

import br.com.subscription.domain.enums.SubscriptionStatus;
import br.com.subscription.domain.model.Subscription;
import br.com.subscription.infrastructure.redis.RedisLockService;
import br.com.subscription.infrastructure.repository.SubscriptionRepository;
import br.com.subscription.service.PaymentService;
import br.com.subscription.service.RenewalService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RenewalConsumerTest {

    @Mock
    private RedisLockService redisLockService;
    @Mock
    private RenewalService renewalService;
    @Mock
    private PaymentService paymentService;
    @Mock
    private SubscriptionRepository subscriptionRepository;

    @InjectMocks
    private RenewalConsumer consumer;

    @Test
    void shouldProcessWhenLockIsAcquired() {

        UUID subscriptionId = UUID.randomUUID();

        when(redisLockService.tryLock(any(), any())).thenReturn(true);

        consumer.consume(subscriptionId);

        verify(renewalService).renew(subscriptionId);
        verify(redisLockService).unlock(any());
    }

    @Test
    void shouldNotProcessMessageWhenLockIsNotAcquired() {
        // given
        UUID subscriptionId = UUID.randomUUID();
        when(redisLockService.tryLock(any(), any())).thenReturn(false);

        // when
        consumer.consume(subscriptionId);

        // then
        verifyNoInteractions(renewalService);
        verify(redisLockService, never()).unlock(any());
    }

    @Test
    void shouldReleaseLockEvenIfProcessingFails() {
        // given
        UUID subscriptionId = UUID.randomUUID();
        when(redisLockService.tryLock(any(), any())).thenReturn(true);
        doThrow(new RuntimeException("error"))
                .when(renewalService).renew(subscriptionId);

        // when
        try {
            consumer.consume(subscriptionId);
        } catch (Exception ignored) {
        }

        // then
        verify(redisLockService).unlock(any());
    }

    private Subscription subscription(UUID subscriptionId) {
        return Subscription.builder()
                .id(subscriptionId)
                .status(SubscriptionStatus.ACTIVE)
                .retryCount(3).build();
    }
}
