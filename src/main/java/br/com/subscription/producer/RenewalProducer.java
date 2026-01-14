package br.com.subscription.producer;

import br.com.subscription.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RenewalProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publish(UUID subscriptionId) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE_RENEWAL,
                RabbitConfig.ROUTING_KEY_RENEWAL,
                subscriptionId.toString()
        );
    }
}
