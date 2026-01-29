package com.tradealert.handlers;

import com.tradealert.models.Rule;
import com.tradealert.providers.PriceProvider;
import com.tradealert.services.AlertService;
import com.tradealert.services.RuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AlertScheduler {

    private static final Logger logger = LoggerFactory.getLogger(AlertScheduler.class);
    private static final long COOLDOWN_SECONDS = 3600; // 1 hour

    private final RuleService ruleService;
    private final AlertService alertService;
    private final PriceProvider priceProvider;
    private final Map<String, Long> lastAlertTimes = new HashMap<>();

    public AlertScheduler(RuleService ruleService, AlertService alertService, PriceProvider priceProvider) {
        this.ruleService = ruleService;
        this.alertService = alertService;
        this.priceProvider = priceProvider;
    }

    @Scheduled(fixedRateString = "${alert.check.interval:60000}") // Default: every 60 seconds
    public void checkAlerts() {
        logger.info("Starting alert check cycle");
        
        List<Rule> activeRules = ruleService.getAllRules(true);
        logger.info("Found {} active rules", activeRules.size());

        for (Rule rule : activeRules) {
            try {
                processRule(rule);
            } catch (Exception e) {
                logger.error("Error processing rule {}: {}", rule.ruleId(), e.getMessage());
            }
        }

        logger.info("Alert check cycle completed");
    }

    private void processRule(Rule rule) {
        if (isInCooldown(rule.ruleId())) {
            logger.debug("Rule {} is in cooldown, skipping", rule.ruleId());
            return;
        }

        double currentPrice = priceProvider.getPrice(rule.symbol());
        logger.debug("Rule {}: {} price = {}, threshold = {}", 
            rule.ruleId(), rule.symbol(), currentPrice, rule.threshold());

        boolean shouldAlert = switch (rule.condition()) {
            case "ABOVE" -> currentPrice > rule.threshold();
            case "BELOW" -> currentPrice < rule.threshold();
            default -> false;
        };

        if (shouldAlert) {
            logger.info("Alert triggered for rule {}: {} {} {} (current: {})",
                rule.ruleId(), rule.symbol(), rule.condition(), rule.threshold(), currentPrice);
            
            alertService.triggerAlert(rule, currentPrice);
            lastAlertTimes.put(rule.ruleId(), Instant.now().getEpochSecond());
        }
    }

    private boolean isInCooldown(String ruleId) {
        Long lastAlert = lastAlertTimes.get(ruleId);
        if (lastAlert == null) {
            return false;
        }
        long elapsed = Instant.now().getEpochSecond() - lastAlert;
        return elapsed < COOLDOWN_SECONDS;
    }
}
