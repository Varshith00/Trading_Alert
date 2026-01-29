package com.tradealert.services;

import com.tradealert.models.Alert;
import com.tradealert.models.Rule;
import com.tradealert.notifiers.TelegramNotifier;
import com.tradealert.repositories.AlertRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AlertService {

    private final AlertRepository repository;
    private final TelegramNotifier notifier;

    public AlertService(AlertRepository repository, TelegramNotifier notifier) {
        this.repository = repository;
        this.notifier = notifier;
    }

    public Alert createAlert(Rule rule, double price) {
        Alert alert = new Alert(
            UUID.randomUUID().toString(),
            rule.ruleId(),
            rule.symbol(),
            price,
            Instant.now().getEpochSecond()
        );
        repository.createAlert(alert);
        return alert;
    }

    public void triggerAlert(Rule rule, double price) {
        Alert alert = createAlert(rule, price);
        String message = formatAlertMessage(rule, price);
        notifier.sendNotification(message);
    }

    public List<Alert> getAlertsForRule(String ruleId) {
        return repository.getAlertsByRule(ruleId);
    }

    private String formatAlertMessage(Rule rule, double price) {
        return String.format(
            "🚨 Alert: %s is %s %.2f (current: %.2f)",
            rule.symbol(),
            rule.condition(),
            rule.threshold(),
            price
        );
    }
}
