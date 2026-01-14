package br.com.subscription.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE_RENEWAL = "subscription.renewal.exchange";
    public static final String QUEUE_RENEWAL = "subscription.renewal.queue";
    public static final String ROUTING_KEY_RENEWAL = "subscription.renewal.key";

    @Bean
    public DirectExchange renewalExchange() {
        return new DirectExchange(EXCHANGE_RENEWAL);
    }

    @Bean
    public Queue renewalQueue() {
        return QueueBuilder.durable(QUEUE_RENEWAL).build();
    }

    @Bean
    public Binding renewalBinding() {
        return BindingBuilder
                .bind(renewalQueue())
                .to(renewalExchange())
                .with(ROUTING_KEY_RENEWAL);
    }
}
