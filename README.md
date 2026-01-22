# Voting Session API

A RESTful API for managing voting sessions in assemblies, built with Spring Boot, Kafka, and PostgreSQL.

## 📋 Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Performance Considerations](#performance-considerations)
- [API Versioning](#api-versioning)
- [Design Decisions](#design-decisions)
- [Feign Integration](#feign-integration)

## ✨ Features

### Core Features
- ✅ Create and manage agendas
- ✅ Open voting sessions with configurable duration (default: 1 minute)
- ✅ Cast votes (YES/NO) with validation
- ✅ One vote per associate per agenda
- ✅ Real-time vote counting and results
- ✅ Automatic session closing when time expires

### Bonus Features
- ✅ **CPF Validation Integration**: Validates if an associate can vote using external API
- ✅ **Kafka Messaging**: Publishes voting results to Kafka when sessions close
- ✅ **Performance Optimized**: Designed for high-volume scenarios with database indexes and async processing
- ✅ **API Versioning**: URI versioning strategy (`/api/v1/`)

## 🏗️ Architecture

The application follows a **layered architecture** with clear separation of concerns:

```
├── api/
│   ├── controller/     # REST endpoints
│   └── dto/           # Data Transfer Objects
├── domain/
│   ├── entity/        # JPA entities
│   └── repository/    # Data access layer
├── service/           # Business logic
├── config/            # Configuration classes
└── exception/         # Custom exceptions and handlers
```

### Key Design Patterns
- **Repository Pattern**: Data access abstraction
- **DTO Pattern**: Decoupling API contracts from domain models
- **Service Layer**: Business logic encapsulation
- **Exception Handling**: Centralized error handling with `@RestControllerAdvice`

## 🛠️ Technologies

- **Java 21** - Latest LTS version
- **Spring Boot 4.0.1** - Framework
- **Spring Data JPA** - Data persistence
- **PostgreSQL** - Production database
- **H2** - In-memory database for tests
- **Apache Kafka** - Message broker
- **Spring Cloud OpenFeign** - Declarative REST client
- **SpringDoc OpenAPI** - API documentation
- **Lombok** - Boilerplate reduction
- **JUnit 5 & Mockito** - Testing
- **Docker & Docker Compose** - Containerization

## 📦 Prerequisites

- **Java 21** (JDK)
- **Docker & Docker Compose** (recommended)
- **Gradle** (included via wrapper)

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd voting-session-api
```

### 2. Start Infrastructure (PostgreSQL + Kafka)

```bash
docker-compose up -d
```

This will start:
- PostgreSQL on `localhost:5432`
- Kafka on `localhost:9092`
- Kafka UI on `http://localhost:8090`

### 3. Run the Application

```bash
./gradlew bootRun
```

The API will be available at `http://localhost:8080`

### 4. Access API Documentation

Open your browser and navigate to:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

### Alternative: Using Docker

Build and run the application with Docker:

```bash
./gradlew build
docker build -t voting-session-api .
docker run -p 8080:8080 --network voting-session-api_voting-network voting-session-api
```

## 📖 API Documentation

### Create Agenda

```http
POST /api/v1/agendas
Content-Type: application/json

{
  "title": "New company policy approval",
  "description": "Discussion about the new remote work policy"
}
```

### Open Voting Session

```http
POST /api/v1/agendas/{agendaId}/sessions
Content-Type: application/json

{
  "durationMinutes": 5
}
```

> **Note**: If `durationMinutes` is not provided, defaults to 1 minute.

### Cast Vote

```http
POST /api/v1/sessions/{sessionId}/votes
Content-Type: application/json

{
  "associateCpf": "12345678901",
  "voteType": "YES"
}
```

### Get Voting Result

```http
GET /api/v1/agendas/{agendaId}/sessions/{sessionId}/result
```

**Response:**
```json
{
  "agendaId": 1,
  "agendaTitle": "New company policy approval",
  "votingSessionId": 1,
  "yesVotes": 15,
  "noVotes": 5,
  "totalVotes": 20,
  "result": "APPROVED",
  "yesPercentage": 75.0,
  "noPercentage": 25.0
}
```

## 🧪 Testing

### Run All Tests

```bash
./gradlew test
```

### Run with Coverage

```bash
./gradlew test jacocoTestReport
```

### Test Structure

- **Unit Tests**: Service layer tests with mocked dependencies
- **Integration Tests**: Controller tests with MockMvc
- **Test Database**: H2 in-memory database

## ⚡ Performance Considerations

### Database Optimizations

1. **Indexes**: 
   - Unique constraint on `(voting_session_id, associate_cpf)` prevents duplicate votes
   - Indexed foreign keys for faster joins

2. **Query Optimization**:
   - Custom queries for vote counting (avoiding full table scans)
   - Lazy loading for relationships

3. **Connection Pooling**: HikariCP (Spring Boot default)

### Scalability

1. **Async Processing**: Kafka messaging doesn't block request threads
2. **Scheduled Tasks**: Automatic session closing runs every 30 seconds
3. **Stateless Design**: Horizontally scalable

### Load Testing

For testing with high volumes:

```bash
# Use tools like Apache JMeter, Gatling, or k6
# Example scenario: 100,000+ concurrent votes
```

## 🔄 API Versioning

**Strategy**: URI Versioning

- **Current Version**: `/api/v1/`
- **Future Versions**: `/api/v2/`, `/api/v3/`, etc.

### Why URI Versioning?

1. **Simplicity**: Easy to understand and use
2. **Cacheability**: Different versions can be cached independently
3. **Browser-friendly**: Easy to test in browsers
4. **Clear separation**: Old and new versions coexist

### Versioning Best Practices

- Maintain backward compatibility within major versions
- Deprecate old versions with clear migration paths
- Document breaking changes in release notes

## 💡 Design Decisions

### 1. Why Kafka for Messaging?

- **Scalability**: Handles high-throughput scenarios
- **Reliability**: Persistent message storage
- **Decoupling**: Voting results can be consumed by multiple services
- **Real-time**: Low-latency message delivery

### 2. CPF Validation Strategy

- **Graceful Degradation**: If external API is down, voting continues
- **Masking**: CPF is masked in logs for privacy
- **Configurable**: Can be disabled via `external.cpf.validation.enabled=false`

### 3. Session Closing Mechanism

- **Scheduled Task**: Runs every 30 seconds to check for expired sessions
- **Idempotent**: Safe to run multiple times
- **Transactional**: Ensures data consistency

### 4. Error Handling

- **Centralized**: `@RestControllerAdvice` handles all exceptions
- **Structured Responses**: Consistent error format across endpoints
- **Logging**: All errors are logged with context

### 5. Data Persistence

- **PostgreSQL**: Production-grade relational database
- **JPA/Hibernate**: ORM for simplified data access
- **Migrations**: Hibernate DDL auto-update (use Flyway/Liquibase for production)

### 6. Testing Approach

- **Unit Tests**: Fast, isolated tests for business logic
- **Integration Tests**: API contract validation
- **H2 Database**: Fast test execution with in-memory DB

## 📊 Monitoring

### Health Check

```http
GET /actuator/health
```

### Metrics

```http
GET /actuator/metrics
```

### Kafka UI

Monitor Kafka topics and messages at: http://localhost:8090

## 🔒 Security Considerations

**Current State**: Authentication/authorization is abstracted (per requirements)

**Production Recommendations**:
- Add Spring Security with JWT
- Implement rate limiting
- Use HTTPS/TLS
- Add input sanitization
- Implement audit logging

## 📝 Logging

Logs are structured with:
- **Timestamp**: ISO-8601 format
- **Level**: DEBUG, INFO, WARN, ERROR
- **Context**: Request IDs, entity IDs

**Log Levels**:
- `INFO`: Application events (session opened, vote cast)
- `DEBUG`: Detailed flow information
- `ERROR`: Exceptions and failures

## 🤝 Contributing

1. Follow the existing code style
2. Write tests for new features
3. Update documentation
4. Use meaningful commit messages

## 🔌 Feign Integration

This application uses **Spring Cloud OpenFeign** for external API integration. Feign provides a declarative approach to HTTP client development.

### Benefits
- **Declarative**: Define API calls as interface methods
- **Less Boilerplate**: No manual HTTP client configuration
- **Built-in Features**: Timeouts, retries, error handling

### Example

```java
@FeignClient(name = "cpf-validation", url = "${external.cpf.validation.url}")
public interface CpfValidationClient {
    @GetMapping("/{cpf}")
    CpfValidationResponse validateCpf(@PathVariable("cpf") String cpf);
}
```

For detailed information, see [FEIGN_INTEGRATION.md](FEIGN_INTEGRATION.md)

## 📄 License

This project is licensed under the Apache 2.0 License.

---

**Author**: Developed as a technical challenge for Software Developer position  
**Date**: January 2026
