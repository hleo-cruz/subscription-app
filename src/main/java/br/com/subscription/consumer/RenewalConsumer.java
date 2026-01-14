package br.com.subscription.consumer;

import br.com.subscription.infrastructure.redis.RedisLockService;
import br.com.subscription.service.RenewalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RenewalConsumer {

    private static final Duration LOCK_TTL = Duration.ofMinutes(5);

    private final RedisLockService redisLockService;
    private final RenewalService renewalService;

    @RabbitListener(queues = "subscription.renewal.queue")
    public void consume(UUID subscriptionId) {

        String lockKey = "subscription:renewal:" + subscriptionId;

        boolean locked = redisLockService.tryLock(lockKey, LOCK_TTL);
        if (!locked) {
            log.info("Renovação já em processamento para subscriptionId={}", subscriptionId);
            return;
        }

        try {
            renewalService.renew(subscriptionId);
        } finally {
            redisLockService.unlock(lockKey);
        }
    }
}
