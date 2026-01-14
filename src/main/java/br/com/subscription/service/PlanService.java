package br.com.subscription.service;

import br.com.subscription.domain.model.Plan;
import br.com.subscription.infrastructure.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;

    @Transactional(readOnly = true)
    public List<Plan> listAll() {
        return planRepository.findAll();
    }
}

