package br.com.subscription.controller.dto.response;

import br.com.subscription.domain.enums.SubscriptionStatus;

import java.time.LocalDate;
import java.util.UUID;

public record SubscriptionResponse(
        UUID id,
        UUID userId,
        UUID planId,
        SubscriptionStatus status,
        LocalDate startDate,
        LocalDate expirationDate,
        Integer retryCount
) {}
