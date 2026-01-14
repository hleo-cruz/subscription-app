package br.com.subscription.controller;

import br.com.subscription.controller.dto.mapper.UserMapper;
import br.com.subscription.controller.dto.request.CreateUserRequest;
import br.com.subscription.controller.dto.response.UserResponse;
import br.com.subscription.domain.model.User;
import br.com.subscription.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {

        User user = UserMapper.toModel(request);
        User created = userService.create(user);

        return UserMapper.toResponse(created);
    }


    @GetMapping("/{userId}")
    public User findById(@PathVariable UUID userId) {
        return userService.findByIdOrThrow(userId);
    }
}
