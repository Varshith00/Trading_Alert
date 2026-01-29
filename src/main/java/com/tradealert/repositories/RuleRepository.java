package com.tradealert.repositories;

import com.tradealert.config.DynamoDbConfig;
import com.tradealert.models.Rule;
import com.tradealert.utils.RepositoryException;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class RuleRepository {

    private final DynamoDbClient dynamoDb;
    private final String tableName;

    public RuleRepository(DynamoDbClient dynamoDb, DynamoDbConfig config) {
        this.dynamoDb = dynamoDb;
        this.tableName = config.getRulesTableName();
    }

    public void createRule(Rule rule) {
        try {
            Map<String, AttributeValue> item = ruleToItem(rule);
            
            PutItemRequest request = PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .conditionExpression("attribute_not_exists(rule_id)")
                .build();
            
            dynamoDb.putItem(request);
        } catch (Exception e) {
            throw new RepositoryException("Failed to create rule: " + e.getMessage(), e);
        }
    }

    public Optional<Rule> getRule(String ruleId) {
        try {
            GetItemRequest request = GetItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("rule_id", AttributeValue.builder().s(ruleId).build()))
                .build();
            
            GetItemResponse response = dynamoDb.getItem(request);
            
            if (!response.hasItem()) {
                return Optional.empty();
            }
            
            return Optional.of(itemToRule(response.item()));
        } catch (Exception e) {
            throw new RepositoryException("Failed to get rule: " + e.getMessage(), e);
        }
    }

    public List<Rule> getAllRules(boolean activeOnly) {
        try {
            ScanRequest.Builder requestBuilder = ScanRequest.builder()
                .tableName(tableName);
            
            if (activeOnly) {
                requestBuilder.filterExpression("active = :active")
                    .expressionAttributeValues(
                        Map.of(":active", AttributeValue.builder().bool(true).build())
                    );
            }
            
            ScanResponse response = dynamoDb.scan(requestBuilder.build());
            
            return response.items().stream()
                .map(this::itemToRule)
                .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RepositoryException("Failed to get rules: " + e.getMessage(), e);
        }
    }

    public void updateRule(Rule rule) {
        try {
            PutItemRequest request = PutItemRequest.builder()
                .tableName(tableName)
                .item(ruleToItem(rule))
                .build();
            
            dynamoDb.putItem(request);
        } catch (Exception e) {
            throw new RepositoryException("Failed to update rule: " + e.getMessage(), e);
        }
    }

    public void deleteRule(String ruleId) {
        try {
            DeleteItemRequest request = DeleteItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("rule_id", AttributeValue.builder().s(ruleId).build()))
                .build();
            
            dynamoDb.deleteItem(request);
        } catch (Exception e) {
            throw new RepositoryException("Failed to delete rule: " + e.getMessage(), e);
        }
    }

    private Map<String, AttributeValue> ruleToItem(Rule rule) {
        return Map.of(
            "rule_id", AttributeValue.builder().s(rule.ruleId()).build(),
            "symbol", AttributeValue.builder().s(rule.symbol()).build(),
            "condition", AttributeValue.builder().s(rule.condition()).build(),
            "threshold", AttributeValue.builder().n(String.valueOf(rule.threshold())).build(),
            "active", AttributeValue.builder().bool(rule.active()).build()
        );
    }

    private Rule itemToRule(Map<String, AttributeValue> item) {
        return new Rule(
            item.get("rule_id").s(),
            item.get("symbol").s(),
            item.get("condition").s(),
            Double.parseDouble(item.get("threshold").n()),
            item.get("active").bool()
        );
    }
}
