package br.com.subscription.service;

import br.com.subscription.domain.model.User;
import br.com.subscription.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User create(User user) {

        if (userRepository.existsByDocument(user.getDocument())) {
            throw new IllegalArgumentException("Usuário já cadastrado com este documento");
        }

        return userRepository.save(user);
    }

    public User findByIdOrThrow(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
    }
}
