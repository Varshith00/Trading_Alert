package com.tradealert.repositories;

import com.tradealert.config.DynamoDbConfig;
import com.tradealert.models.Alert;
import com.tradealert.utils.RepositoryException;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class AlertRepository {

    private final DynamoDbClient dynamoDb;
    private final String tableName;

    public AlertRepository(DynamoDbClient dynamoDb, DynamoDbConfig config) {
        this.dynamoDb = dynamoDb;
        this.tableName = config.getAlertsTableName();
    }

    public void createAlert(Alert alert) {
        try {
            Map<String, AttributeValue> item = alertToItem(alert);
            
            PutItemRequest request = PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .build();
            
            dynamoDb.putItem(request);
        } catch (Exception e) {
            throw new RepositoryException("Failed to create alert: " + e.getMessage(), e);
        }
    }

    public List<Alert> getAlertsByRule(String ruleId) {
        try {
            ScanRequest request = ScanRequest.builder()
                .tableName(tableName)
                .filterExpression("rule_id = :rule_id")
                .expressionAttributeValues(
                    Map.of(":rule_id", AttributeValue.builder().s(ruleId).build())
                )
                .build();
            
            ScanResponse response = dynamoDb.scan(request);
            
            return response.items().stream()
                .map(this::itemToAlert)
                .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RepositoryException("Failed to get alerts: " + e.getMessage(), e);
        }
    }

    private Map<String, AttributeValue> alertToItem(Alert alert) {
        return Map.of(
            "alert_id", AttributeValue.builder().s(alert.alertId()).build(),
            "rule_id", AttributeValue.builder().s(alert.ruleId()).build(),
            "symbol", AttributeValue.builder().s(alert.symbol()).build(),
            "price", AttributeValue.builder().n(String.valueOf(alert.price())).build(),
            "timestamp", AttributeValue.builder().n(String.valueOf(alert.timestamp())).build()
        );
    }

    private Alert itemToAlert(Map<String, AttributeValue> item) {
        return new Alert(
            item.get("alert_id").s(),
            item.get("rule_id").s(),
            item.get("symbol").s(),
            Double.parseDouble(item.get("price").n()),
            Long.parseLong(item.get("timestamp").n())
        );
    }
}
