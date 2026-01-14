package br.com.subscription.scheduller;

import br.com.subscription.domain.enums.SubscriptionStatus;
import br.com.subscription.domain.model.Subscription;
import br.com.subscription.infrastructure.repository.SubscriptionHistoryRepository;
import br.com.subscription.infrastructure.repository.SubscriptionRepository;
import br.com.subscription.producer.RenewalProducer;
import br.com.subscription.service.SubscriptionService;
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
public class CancellationFinalizerScheduler {

    private final SubscriptionService subscriptionService;

    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void processExpiredSubscriptions() {

        LocalDate today = LocalDate.now();

        log.info("Buscando assinaturas para cancelamento {}", today);

        List<Subscription> subscriptions =
                subscriptionService.findSubscriptionsToCancel(today);

        log.info("Encontradas {} assinaturas para cancelamento", subscriptions.size());

        for (Subscription subscription : subscriptions) {
            try {

                subscriptionService.cancelSubscription(subscription.getId());
                log.info("Assinatura id: {} cancelada com sucesso", subscription.getId());

            } catch (Exception ex) {
                log.error(
                        "Erro ao processar renovação da subscriptionId={}",
                        subscription.getId(),
                        ex
                );
            }
        }
    }

    public static void main(String[] args) {
        LocalDate today = LocalDate.now();

        log.info("Buscando assinaturas para cancelamento {}", today);
    }
}
