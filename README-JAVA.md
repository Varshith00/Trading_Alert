# Trade Alert System - Java Implementation

Spring Boot implementation of the Trade Alert System with the same working principles as the Python version.

## Architecture

This Java implementation mirrors the Python application structure:

- **Models**: Immutable records for `Rule` and `Alert`
- **Controllers**: REST API endpoints (`/health`, `/rules`)
- **Services**: Business logic (`RuleService`, `AlertService`)
- **Repositories**: DynamoDB data access (`RuleRepository`, `AlertRepository`)
- **Providers**: Price fetching from Yahoo Finance and Stooq
- **Notifiers**: Telegram notifications
- **Handlers**: Scheduled alert checking
- **Config**: AWS and Telegram configuration
- **Utils**: Custom exceptions

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- AWS account with DynamoDB tables
- Telegram bot (optional)

## DynamoDB Tables

Create the same tables as Python version:

**TradeAlertRules**
- Primary Key: `rule_id` (String)

**TradeAlertHistory**
- Primary Key: `alert_id` (String)
- Optional GSI on `rule_id` for faster lookups

## Build and Run

### Local Development

```bash
# Build the project
mvn clean package

# Run the application
mvn spring-boot:run

# Or run the JAR
java -jar target/trade-alert-system-1.0.0.jar
```

### With Environment Variables

```bash
export AWS_REGION=us-east-1
export DYNAMODB_TABLE_RULES=TradeAlertRules
export DYNAMODB_TABLE_ALERTS=TradeAlertHistory
export TELEGRAM_BOT_TOKEN=your_bot_token
export TELEGRAM_CHAT_ID=your_chat_id

mvn spring-boot:run
```

### Using Docker

```bash
# Build Docker image
docker build -f Dockerfile.java -t trade-alert-java .

# Run container
docker run -p 8080:8080 \
  -e AWS_REGION=us-east-1 \
  -e DYNAMODB_TABLE_RULES=TradeAlertRules \
  -e DYNAMODB_TABLE_ALERTS=TradeAlertHistory \
  -e TELEGRAM_BOT_TOKEN=your_bot_token \
  -e TELEGRAM_CHAT_ID=your_chat_id \
  trade-alert-java
```

## API Endpoints

Same as Python version:

**GET /health**
```bash
curl http://localhost:8080/health
```

**GET /rules**
```bash
curl http://localhost:8080/rules
curl http://localhost:8080/rules?active=true
```

**POST /rules**
```bash
curl -X POST http://localhost:8080/rules \
  -H "Content-Type: application/json" \
  -d '{
    "symbol": "AAPL",
    "condition": "ABOVE",
    "threshold": 150.0,
    "active": true
  }'
```

## Configuration

All configuration is in `src/main/resources/application.properties`:

- `server.port`: HTTP port (default: 8080)
- `aws.region`: AWS region
- `dynamodb.table.rules`: Rules table name
- `dynamodb.table.alerts`: Alerts table name
- `telegram.bot.token`: Telegram bot token
- `telegram.chat.id`: Telegram chat ID
- `alert.check.interval`: Check interval in milliseconds (default: 60000 = 1 minute)

## Key Differences from Python Version

1. **Language Features**:
   - Uses Java 17 Records for immutable models
   - Spring Boot for dependency injection and web framework
   - OkHttp for HTTP requests instead of Python requests

2. **Type Safety**:
   - Compile-time type checking
   - Stricter validation

3. **Scheduling**:
   - Uses Spring's `@Scheduled` annotation
   - Configurable via `application.properties`

4. **Dependencies**:
   - AWS SDK v2 for Java
   - Jackson for JSON processing
   - SLF4J/Logback for logging

## AWS IAM Permissions

Same as Python version:
- `dynamodb:PutItem`, `GetItem`, `Scan`, `Query`, `UpdateItem`, `DeleteItem`
- `logs:CreateLogStream`, `PutLogEvents`

## Development

### Project Structure

```
src/main/java/com/tradealert/
├── Application.java              # Main entry point
├── controllers/
│   └── RuleController.java       # REST endpoints
├── models/
│   ├── Rule.java                 # Rule record
│   └── Alert.java                # Alert record
├── services/
│   ├── RuleService.java          # Rule business logic
│   └── AlertService.java         # Alert business logic
├── repositories/
│   ├── RuleRepository.java       # Rule DynamoDB access
│   └── AlertRepository.java      # Alert DynamoDB access
├── providers/
│   ├── PriceProvider.java        # Price provider interface
│   └── YFinancePriceProvider.java # Yahoo Finance implementation
├── notifiers/
│   ├── Notifier.java             # Notifier interface
│   └── TelegramNotifier.java     # Telegram implementation
├── handlers/
│   └── AlertScheduler.java       # Scheduled alert checking
├── config/
│   ├── DynamoDbConfig.java       # DynamoDB configuration
│   └── TelegramConfig.java       # Telegram configuration
└── utils/
    ├── ValidationException.java
    ├── RepositoryException.java
    └── PriceProviderException.java
```

## Testing

```bash
# Run tests
mvn test

# Run with coverage
mvn verify
```

## Deployment

Same deployment options as Python version:
- AWS EC2
- AWS ECS/Fargate
- Kubernetes
- Any container platform

The Spring Boot application is packaged as an executable JAR with embedded Tomcat.
