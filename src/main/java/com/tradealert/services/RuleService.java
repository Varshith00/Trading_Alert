package com.tradealert.services;

import com.tradealert.models.Rule;
import com.tradealert.repositories.RuleRepository;
import com.tradealert.utils.ValidationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RuleService {

    private final RuleRepository repository;

    public RuleService(RuleRepository repository) {
        this.repository = repository;
    }

    public Rule createRule(String symbol, String condition, double threshold, boolean active) {
        try {
            Rule rule = new Rule(
                UUID.randomUUID().toString(),
                symbol.toUpperCase(),
                condition.toUpperCase(),
                threshold,
                active
            );
            repository.createRule(rule);
            return rule;
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
    }

    public List<Rule> getAllRules(boolean activeOnly) {
        return repository.getAllRules(activeOnly);
    }

    public Rule getRule(String ruleId) {
        return repository.getRule(ruleId)
            .orElseThrow(() -> new ValidationException("Rule not found: " + ruleId));
    }
}
