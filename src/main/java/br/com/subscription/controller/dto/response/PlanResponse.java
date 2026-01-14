package br.com.subscription.controller.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record PlanResponse(
        UUID id,
        String name,
        BigDecimal price
) {}
