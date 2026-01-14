package br.com.subscription.controller;

import br.com.subscription.controller.dto.request.CreateSubscriptionRequest;
import br.com.subscription.controller.dto.mapper.SubscriptionMapper;
import br.com.subscription.controller.dto.response.SubscriptionResponse;
import br.com.subscription.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar uma nova assinatura")
    public SubscriptionResponse create(@RequestBody CreateSubscriptionRequest request) {

        return SubscriptionMapper.toResponse(
                subscriptionService.createSubscription(
                        request.userId(),
                        request.planId()
                )
        );
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Buscar assinatura do usuário")
    public SubscriptionResponse getByUser(@PathVariable UUID userId) {

        return SubscriptionMapper.toResponse(
                subscriptionService.getByUserId(userId)
        );
    }

    @PatchMapping("/{subscriptionId}/cancel")
    @Operation(summary = "Cancelar assinatura (RENEW_BLOCKED)")
    public SubscriptionResponse cancel(@PathVariable UUID subscriptionId) {

        return SubscriptionMapper.toResponse(
                subscriptionService.markToCancel(subscriptionId)
        );
    }
}
