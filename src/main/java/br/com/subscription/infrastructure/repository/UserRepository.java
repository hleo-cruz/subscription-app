package br.com.subscription.infrastructure.repository;

import br.com.subscription.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);
    boolean existsByDocument(String document);
    Optional<User> findByDocument(String document);
}
