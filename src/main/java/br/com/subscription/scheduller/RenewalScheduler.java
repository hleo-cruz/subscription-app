package br.com.subscription.scheduller;

import br.com.subscription.domain.enums.SubscriptionStatus;
import br.com.subscription.domain.model.Subscription;
import br.com.subscription.infrastructure.repository.SubscriptionRepository;
import br.com.subscription.producer.RenewalProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RenewalScheduler {

    private final SubscriptionRepository subscriptionRepository;
    private final RenewalProducer producer;

    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void processExpiredSubscriptions() {

        LocalDate today = LocalDate.now();

        log.info("Buscando assinaturas para renovação {}", today);

        List<Subscription> subscriptions =
                subscriptionRepository.findSubscriptionsToRenew(today);

        log.info("Encontradas {} assinaturas para renovação", subscriptions.size());

        for (Subscription subscription : subscriptions) {
            try {
                // Orquestração simples: delega ao service
                producer.publish(subscription.getId());
            } catch (Exception ex) {
                log.error(
                        "Erro ao processar renovação da subscriptionId={}",
                        subscription.getId(),
                        ex
                );
            }
        }
    }
}
