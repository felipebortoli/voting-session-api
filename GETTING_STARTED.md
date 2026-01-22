# Getting Started Guide

This guide will help you set up and run the Voting Session API.

## Prerequisites

- Java 21 JDK
- Docker and Docker Compose
- Git

## Quick Start (5 minutes)

### 1. Start Infrastructure

```bash
docker-compose up -d
```

Wait for all services to be healthy (about 30 seconds):

```bash
docker-compose ps
```

You should see:
- `voting-session-postgres` - healthy
- `voting-session-kafka` - healthy
- `voting-session-zookeeper` - running
- `voting-session-kafka-ui` - running

### 2. Run the Application

```bash
./gradlew bootRun
```

Wait for the message: `Started VotingSessionApiApplication`

### 3. Verify Installation

Open your browser:
- API Docs: http://localhost:8080/swagger-ui.html
- Health Check: http://localhost:8080/actuator/health
- Kafka UI: http://localhost:8090

## Step-by-Step Tutorial

### Create an Agenda

```bash
curl -X POST http://localhost:8080/api/v1/agendas \
  -H "Content-Type: application/json" \
  -d '{
    "title": "New Company Policy",
    "description": "Vote on the new remote work policy"
  }'
```

**Response:**
```json
{
  "id": 1,
  "title": "New Company Policy",
  "description": "Vote on the new remote work policy",
  "createdAt": "2026-01-21T10:00:00"
}
```

### Open a Voting Session

```bash
curl -X POST http://localhost:8080/api/v1/agendas/1/sessions \
  -H "Content-Type: application/json" \
  -d '{
    "durationMinutes": 5
  }'
```

**Response:**
```json
{
  "id": 1,
  "agendaId": 1,
  "startTime": "2026-01-21T10:01:00",
  "endTime": "2026-01-21T10:06:00",
  "durationMinutes": 5,
  "status": "OPEN",
  "isOpen": true
}
```

### Cast Votes

Generate valid CPFs at: https://www.4devs.com.br/gerador_de_cpf

```bash
# Vote YES
curl -X POST http://localhost:8080/api/v1/sessions/1/votes \
  -H "Content-Type: application/json" \
  -d '{
    "associateCpf": "12345678901",
    "voteType": "YES"
  }'

# Vote NO
curl -X POST http://localhost:8080/api/v1/sessions/1/votes \
  -H "Content-Type: application/json" \
  -d '{
    "associateCpf": "98765432109",
    "voteType": "NO"
  }'
```

**Response:**
```json
{
  "id": 1,
  "votingSessionId": 1,
  "associateCpf": "12345678901",
  "voteType": "YES",
  "votedAt": "2026-01-21T10:02:00"
}
```

### Get Voting Results

```bash
curl http://localhost:8080/api/v1/agendas/1/sessions/1/result
```

**Response:**
```json
{
  "agendaId": 1,
  "agendaTitle": "New Company Policy",
  "votingSessionId": 1,
  "yesVotes": 15,
  "noVotes": 5,
  "totalVotes": 20,
  "result": "APPROVED",
  "yesPercentage": 75.0,
  "noPercentage": 25.0
}
```

### Monitor Kafka Messages

1. Open Kafka UI: http://localhost:8090
2. Click on "Topics"
3. Select "voting-result-topic"
4. View messages published when sessions close

## Running Tests

### All Tests

```bash
./gradlew test
```

### Specific Test Class

```bash
./gradlew test --tests AgendaServiceTest
```

### With Coverage Report

```bash
./gradlew test jacocoTestReport
open build/reports/jacoco/test/html/index.html
```

## Configuration

### Database

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/voting_session_db
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### Kafka

```properties
spring.kafka.bootstrap-servers=localhost:9092
kafka.topic.voting-result=voting-result-topic
```

### CPF Validation

To disable external CPF validation:

```properties
external.cpf.validation.enabled=false
```

## Troubleshooting

### Port Already in Use

If port 8080 is already in use:

```properties
server.port=8081
```

### Database Connection Error

Ensure PostgreSQL is running:

```bash
docker-compose ps postgres
docker-compose logs postgres
```

Restart if needed:

```bash
docker-compose restart postgres
```

### Kafka Connection Error

Ensure Kafka is running:

```bash
docker-compose ps kafka
docker-compose logs kafka
```

Wait for Kafka to be fully started (may take 30-60 seconds).

### Application Won't Start

Check logs for errors:

```bash
./gradlew bootRun --stacktrace
```

Common issues:
- Java version (must be 21+)
- Database not accessible
- Kafka not started

## Environment Profiles

### Development (default)

```bash
./gradlew bootRun
```

### Test

```bash
./gradlew bootRun --args='--spring.profiles.active=test'
```

Uses H2 in-memory database and disables Kafka.

## Stopping Services

### Stop Application

Press `Ctrl+C` in the terminal running the application.

### Stop Infrastructure

```bash
docker-compose down
```

To remove volumes (data will be lost):

```bash
docker-compose down -v
```

## Next Steps

1. Explore the API documentation: http://localhost:8080/swagger-ui.html
2. Read the architecture documentation: [ARCHITECTURE.md](ARCHITECTURE.md)
3. Review the code structure in `src/main/java/com/voting/session/`
4. Try load testing with tools like Apache JMeter or k6

## Support

For issues or questions, check:
- README.md for general information
- ARCHITECTURE.md for technical decisions
- Swagger UI for API details
- Application logs for errors

Happy coding! 🚀
