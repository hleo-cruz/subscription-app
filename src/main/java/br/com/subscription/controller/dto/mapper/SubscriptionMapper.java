package br.com.subscription.controller.dto.mapper;

import br.com.subscription.controller.dto.response.SubscriptionResponse;
import br.com.subscription.domain.model.Subscription;

public class SubscriptionMapper {

    public static SubscriptionResponse toResponse(Subscription s) {
        return new SubscriptionResponse(
                s.getId(),
                s.getUser().getId(),
                s.getPlan().getId(),
                s.getStatus(),
                s.getStartDate(),
                s.getExpirationDate(),
                s.getRetryCount()
        );
    }
}
