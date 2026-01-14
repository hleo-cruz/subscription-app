package br.com.subscription.infrastructure.repository;

import br.com.subscription.domain.enums.SubscriptionStatus;
import br.com.subscription.domain.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    Optional<Subscription> findByUserId(UUID userId);

    @Query(value = """
                SELECT *
                FROM tb_subscription
                WHERE expiration_date = :date
                  AND status = 'ACTIVE'
                FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<Subscription> findSubscriptionsToRenew(
            LocalDate date
    );

    @Query(value = """
                SELECT *
                FROM tb_subscription
                WHERE expiration_date = :date
                  AND status = 'RENEW_BLOCKED'
                FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<Subscription> findSubscriptionsToCancel(
            LocalDate date
    );
}
