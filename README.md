# Instructions / Trades Capture Service

A Spring Boot microservice that ingests trade instructions via file upload or Kafka, transforms them to a canonical form, converts to a platform JSON, and publishes to Kafka.

## Build & Run

```bash
mvn clean package
mvn spring-boot:run
```

Health:
```bash
curl http://localhost:8080/api/health
```

Upload CSV (columns: `trade_id,security_id,amount,type,account_number`):
```bash
curl -F "file=@sample/trades.csv" http://localhost:8080/api/upload
```

## Tests

Run unit & integration tests with embedded Kafka:
```bash
mvn test
```

## Kafka Topics

- inbound: `instructions.inbound` (CSV lines)
- outbound: `instructions.outbound` (platform JSON)
