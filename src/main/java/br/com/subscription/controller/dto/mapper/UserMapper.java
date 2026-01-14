package br.com.subscription.controller.dto.mapper;

import br.com.subscription.controller.dto.request.CreateUserRequest;
import br.com.subscription.controller.dto.response.UserResponse;
import br.com.subscription.domain.model.User;

import java.time.LocalDateTime;
import java.util.UUID;

public class UserMapper {

    public static User toModel(CreateUserRequest request) {
        return User.builder()
                .id(UUID.randomUUID())
                .name(request.name())
                .email(request.email())
                .document(request.document())
                .age(request.age())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getDocument(),
                user.getAge()
        );
    }
}
