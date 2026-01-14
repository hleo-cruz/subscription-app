package br.com.subscription.infrastructure.repository;

import br.com.subscription.domain.model.Plan;
import br.com.subscription.domain.enums.PlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlanRepository extends JpaRepository<Plan, UUID> {

    List<Plan> findByStatus(PlanStatus status);
}
