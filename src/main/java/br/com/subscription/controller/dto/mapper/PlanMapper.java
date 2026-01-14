package br.com.subscription.controller.dto.mapper;

import br.com.subscription.controller.dto.response.PlanResponse;
import br.com.subscription.domain.model.Plan;

public class PlanMapper {

    public static PlanResponse toResponse(Plan s) {
        return new PlanResponse(
                s.getId(),
                s.getDescription(),
                s.getMonthlyPrice()
        );
    }
}
