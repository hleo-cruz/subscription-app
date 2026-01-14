package br.com.subscription.controller;

import br.com.subscription.controller.dto.mapper.PlanMapper;
import br.com.subscription.controller.dto.response.PlanResponse;
import br.com.subscription.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @GetMapping
    public List<PlanResponse> list() {
        return planService.listAll()
                .stream()
                .map(PlanMapper::toResponse)
                .toList();
    }
}

