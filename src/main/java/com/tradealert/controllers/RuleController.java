package com.tradealert.controllers;

import com.tradealert.models.Rule;
import com.tradealert.services.RuleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping
public class RuleController {

    private final RuleService ruleService;

    public RuleController(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "healthy",
            "service", "trade-alert-system"
        );
    }

    @GetMapping("/rules")
    public List<Rule> listRules(@RequestParam(required = false) Optional<Boolean> active) {
        return ruleService.getAllRules(active.orElse(false));
    }

    @PostMapping("/rules")
    public ResponseEntity<Rule> createRule(@Valid @RequestBody RuleCreateRequest request) {
        try {
            Rule rule = ruleService.createRule(
                request.symbol(),
                request.condition(),
                request.threshold(),
                request.active()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(rule);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    public record RuleCreateRequest(
        @NotBlank String symbol,
        @NotBlank String condition,
        @Positive double threshold,
        boolean active
    ) {
        public RuleCreateRequest {
            if (active == false) {
                active = true;
            }
        }
    }
}
