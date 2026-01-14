package br.com.subscription.service;

import br.com.subscription.domain.model.Subscription;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PaymentService {

    /**
     * Simula a cobrança de uma assinatura.
     * Implementação fake, determinística e previsível.
     */
    public boolean charge(Subscription subscription) {

        // Regra fake simples:
        // aprova quando retryCount é par
        boolean approved = subscription.getRetryCount() % 2 == 0;

        log.info("Pagamento {} para subscriptionId={}",
                approved ? "APROVADO" : "RECUSADO",
                subscription.getId()
        );

        return approved;
    }
}
