package br.com.subscription.controller.dto.request;

import jakarta.validation.constraints.*;

public record CreateUserRequest(

        @NotBlank
        String name,
        @Email
        @NotBlank
        String email,
        @NotBlank
        String document,
        @Min(18)
        Integer age
) {}
