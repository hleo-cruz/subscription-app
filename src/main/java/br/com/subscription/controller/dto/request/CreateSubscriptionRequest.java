package br.com.subscription.controller.dto.request;

import java.util.UUID;

public record CreateSubscriptionRequest(
        UUID userId,
        UUID planId
) {}
