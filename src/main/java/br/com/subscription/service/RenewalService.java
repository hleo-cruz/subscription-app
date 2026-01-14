package br.com.subscription.service;

import br.com.subscription.domain.enums.SubscriptionStatus;
import br.com.subscription.domain.model.Subscription;
import br.com.subscription.domain.model.SubscriptionHistory;
import br.com.subscription.infrastructure.repository.SubscriptionHistoryRepository;
import br.com.subscription.infrastructure.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RenewalService {

    private static final int MAX_RETRIES = 3;

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionHistoryRepository historyRepository;
    private final PaymentService paymentService;

    /**
     * Processa a renovação de uma assinatura.
     * Deve ser idempotente e validar status atual antes de qualquer ação.
     */
    @Transactional
    public void renew(UUID subscriptionId) {

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new IllegalStateException("Assinatura não encontrada"));

        // Se não estiver ATIVA, aborta (ex: cancelada enquanto estava em retry)
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            return;
        }

        boolean paymentApproved = paymentService.charge(subscription);

        if (paymentApproved) {
            applySuccessfulRenewal(subscription);
        } else {
            applyFailedRenewal(subscription);
        }
    }

    private void applySuccessfulRenewal(Subscription subscription) {

        LocalDate newStartDate = subscription.getExpirationDate();
        LocalDate newExpirationDate = newStartDate.plusMonths(1);

        subscription.setStartDate(newStartDate);
        subscription.setExpirationDate(newExpirationDate);
        subscription.setRetryCount(0);
        subscription.setUpdatedAt(LocalDateTime.now());

        subscriptionRepository.save(subscription);

        historyRepository.save(
                SubscriptionHistory.builder()
                        .id(UUID.randomUUID())
                        .subscription(subscription)
                        .status(SubscriptionStatus.ACTIVE)
                        .eventDate(LocalDateTime.now())
                        .build()
        );
    }

    private void applyFailedRenewal(Subscription subscription) {

        int attempts = subscription.getRetryCount() + 1;
        subscription.setRetryCount(attempts);
        subscription.setUpdatedAt(LocalDateTime.now());

        if (attempts >= MAX_RETRIES) {
            subscription.setStatus(SubscriptionStatus.SUSPENDED);

            historyRepository.save(
                    SubscriptionHistory.builder()
                            .id(UUID.randomUUID())
                            .subscription(subscription)
                            .status(SubscriptionStatus.SUSPENDED)
                            .eventDate(LocalDateTime.now())
                            .build()
            );
        }

        subscriptionRepository.save(subscription);
    }
}
