package com.tradealert.models;

public record Alert(
    String alertId,
    String ruleId,
    String symbol,
    double price,
    long timestamp
) {
}
