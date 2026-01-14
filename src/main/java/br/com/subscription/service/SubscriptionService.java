package br.com.subscription.service;

import br.com.subscription.domain.enums.SubscriptionStatus;
import br.com.subscription.domain.model.Plan;
import br.com.subscription.domain.model.Subscription;
import br.com.subscription.domain.model.SubscriptionHistory;
import br.com.subscription.domain.model.User;
import br.com.subscription.infrastructure.repository.PlanRepository;
import br.com.subscription.infrastructure.repository.SubscriptionHistoryRepository;
import br.com.subscription.infrastructure.repository.SubscriptionRepository;
import br.com.subscription.infrastructure.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static br.com.subscription.domain.enums.SubscriptionStatus.*;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final UserRepository userRepository;
    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionHistoryRepository historyRepository;

    /**
     * Cria uma nova assinatura garantindo:
     * - usuário existente
     * - plano existente e ativo
     * - apenas uma assinatura por usuário
     */
    @Transactional
    public Subscription createSubscription(UUID userId, UUID planId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado"));

        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new EntityNotFoundException("Plano não encontrado"));

        // regra: 1 assinatura por usuário
        subscriptionRepository.findByUserId(user.getId())
                .filter(s -> s.getStatus().isActive())
                .ifPresent(s -> {
                    throw new IllegalStateException("Usuário já possui uma assinatura");
                });

        LocalDate startDate = LocalDate.now();
        LocalDate expirationDate = startDate.plusMonths(1);

        Subscription subscription = Subscription.builder()
                .id(UUID.randomUUID())
                .user(user)
                .plan(plan)
                .status(ACTIVE)
                .startDate(startDate)
                .expirationDate(expirationDate)
                .retryCount(0)
                .createdAt(LocalDateTime.now())
                .build();

        Subscription saved = subscriptionRepository.save(subscription);

        saveHistory(saved);

        return saved;
    }

    /**
     * Busca a assinatura atual do usuário
     */
    @Transactional(readOnly = true)
    public Subscription getByUserId(UUID userId) {
        return subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Assinatura não encontrada"));
    }

    /**
     * Marca assinatura para ser cancelada(RENEW_BLOCKED)
     * Usuário continua com acesso até a data de expiração
     */
    @Transactional
    public Subscription markToCancel(UUID subscriptionId) {

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new EntityNotFoundException("Assinatura não encontrada"));

        if (subscription.getStatus() != ACTIVE) {
            throw new IllegalStateException("Apenas assinaturas ativas podem ser canceladas");
        }

        subscription.setStatus(RENEW_BLOCKED);
        subscription.setUpdatedAt(LocalDateTime.now());

        Subscription updated = subscriptionRepository.save(subscription);

        saveHistory(updated);

        return updated;
    }

    /**
     * Cancela assinatura do usuario ( CANCELED )
     */
    @Transactional
    public Subscription cancelSubscription(UUID subscriptionId) {

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new EntityNotFoundException("Assinatura não encontrada"));

        if (subscription.getStatus() != RENEW_BLOCKED) {
            throw new IllegalStateException("Apenas assinaturas com status 'RENEW_BLOCKED' podem ser canceladas");
        }

        subscription.setStatus(CANCELED);
        subscription.setUpdatedAt(LocalDateTime.now());

        Subscription updated = subscriptionRepository.save(subscription);

        saveHistory(updated);

        return updated;
    }

    private void saveHistory(Subscription subscription) {
        historyRepository.save(
                SubscriptionHistory.builder()
                        .id(UUID.randomUUID())
                        .subscription(subscription)
                        .status(subscription.getStatus())
                        .eventDate(LocalDateTime.now())
                        .build());
    }

    public List<Subscription> findSubscriptionsToCancel(LocalDate date) {
        return subscriptionRepository.findSubscriptionsToCancel(date);
    }
}
