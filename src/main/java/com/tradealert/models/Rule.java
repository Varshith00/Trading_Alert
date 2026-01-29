package com.tradealert.models;

import java.util.Set;

public record Rule(
    String ruleId,
    String symbol,
    String condition,
    double threshold,
    boolean active
) {
    private static final Set<String> VALID_CONDITIONS = Set.of("ABOVE", "BELOW");

    public Rule {
        if (!VALID_CONDITIONS.contains(condition)) {
            throw new IllegalArgumentException(
                "Invalid condition " + condition + ". Must be one of " + VALID_CONDITIONS
            );
        }
        if (threshold <= 0) {
            throw new IllegalArgumentException("Threshold must be > 0");
        }
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol is required");
        }
    }

    public Rule withActive(boolean newActive) {
        return new Rule(ruleId, symbol, condition, threshold, newActive);
    }
}
