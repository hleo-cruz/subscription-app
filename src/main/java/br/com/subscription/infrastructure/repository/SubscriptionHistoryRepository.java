package br.com.subscription.infrastructure.repository;

import br.com.subscription.domain.model.SubscriptionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubscriptionHistoryRepository
        extends JpaRepository<SubscriptionHistory, UUID> {
}
