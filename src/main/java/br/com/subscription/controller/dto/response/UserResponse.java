package br.com.subscription.controller.dto.response;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        String document,
        Integer age
) {}
