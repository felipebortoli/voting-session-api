# Architecture Decision Record (ADR)

## Overview

This document explains the architectural decisions made during the development of the Voting Session API.

## Technology Stack Decisions

### Java 21

**Decision**: Use Java 21 (LTS)

**Rationale**:
- Latest LTS version with long-term support
- Virtual threads for improved performance
- Pattern matching and sealed classes for better code quality
- Enhanced performance over Java 17

**Alternatives Considered**:
- Java 17: More conservative choice but missing latest features
- Kotlin: Would add learning curve for Java teams

### Spring Boot 4.0.1

**Decision**: Use Spring Boot 4.0.1

**Rationale**:
- Latest stable version with best practices
- Built-in support for observability and metrics
- Excellent ecosystem and community support
- Auto-configuration reduces boilerplate

**Alternatives Considered**:
- Quarkus: Better startup time but smaller ecosystem
- Micronaut: Good performance but less mature

### PostgreSQL

**Decision**: Use PostgreSQL as primary database

**Rationale**:
- ACID compliant for data consistency
- Excellent performance for read-heavy workloads
- Support for complex queries and indexes
- Wide adoption and tooling support

**Alternatives Considered**:
- MySQL: Less feature-rich for complex queries
- MongoDB: Not suitable for transactional voting data

### Apache Kafka

**Decision**: Use Kafka for messaging

**Rationale**:
- High throughput (handles millions of messages/sec)
- Persistent message storage
- Event sourcing capabilities
- Industry standard for event-driven architectures

**Alternatives Considered**:
- RabbitMQ: Lower throughput, different use case
- AWS SQS: Cloud vendor lock-in
- Redis Streams: Less mature, limited persistence

## Architectural Patterns

### Layered Architecture

**Decision**: Use traditional layered architecture

```
Controller → Service → Repository → Database
```

**Rationale**:
- Clear separation of concerns
- Easy to understand and maintain
- Well-documented pattern
- Suitable for CRUD-heavy applications

**Alternatives Considered**:
- Hexagonal Architecture: Over-engineering for this use case
- CQRS: Unnecessary complexity for current requirements

### Repository Pattern

**Decision**: Use Spring Data JPA repositories

**Rationale**:
- Abstraction over data access
- Reduces boilerplate code
- Built-in pagination and sorting
- Type-safe query methods

### DTO Pattern

**Decision**: Separate DTOs from entities

**Rationale**:
- Decouples API contracts from domain model
- Prevents over/under-fetching
- Enables API evolution without database changes
- Security: doesn't expose internal structure

## Design Decisions

### Vote Uniqueness

**Decision**: Unique constraint on `(voting_session_id, associate_cpf)`

**Rationale**:
- Database-level enforcement prevents race conditions
- Better than application-level checks
- Ensures data integrity even with concurrent requests

**Implementation**:
```java
@UniqueConstraint(columnNames = {"voting_session_id", "associate_cpf"})
```

### Session Closing Mechanism

**Decision**: Scheduled task checks for expired sessions every 30 seconds

**Rationale**:
- Simple and reliable
- Doesn't require complex distributed scheduling
- 30-second interval balances timeliness vs. system load
- Idempotent implementation allows safe retries

**Alternatives Considered**:
- Quartz Scheduler: Over-engineering for simple periodic task
- TTL in database: Not supported in PostgreSQL
- Event-driven expiration: More complex, harder to debug

### HTTP Client for External Integration

**Decision**: Use Spring Cloud OpenFeign

**Rationale**:
- Declarative REST client (less boilerplate)
- Built-in load balancing support
- Easy timeout and retry configuration
- Native integration with Spring Boot
- Better error handling with custom ErrorDecoder

**Implementation**:
```java
@FeignClient(name = "cpf-validation-client", url = "${external.cpf.validation.url}")
public interface CpfValidationClient {
    @GetMapping("/{cpf}")
    CpfValidationResponse validateCpf(@PathVariable("cpf") String cpf);
}
```

**Alternatives Considered**:
- WebClient: More verbose, reactive approach not needed
- RestTemplate: Deprecated in favor of WebClient/Feign
- OkHttp/Apache HttpClient: Lower-level, more boilerplate

### CPF Validation Strategy

**Decision**: Graceful degradation when external API fails

**Rationale**:
- Voting shouldn't fail due to external dependency
- Better user experience
- Can be monitored and alerted separately
- Configurable via property

**Implementation**:
```java
try {
    validateCpf();
} catch (Exception e) {
    log.warn("Validation failed, allowing vote in degraded mode");
}
```

### Kafka Message Publishing

**Decision**: Async publishing with CompletableFuture

**Rationale**:
- Non-blocking operation
- Doesn't slow down response time
- Failures are logged but don't block the flow
- Suitable for fire-and-forget scenarios

### Error Handling

**Decision**: Centralized exception handling with `@RestControllerAdvice`

**Rationale**:
- Consistent error responses
- Single source of truth for error handling
- Easier to maintain
- Proper HTTP status codes

**Structure**:
```
ResourceNotFoundException → 404
BusinessException → 400
ExternalApiException → 503
ValidationException → 400
Generic Exception → 500
```

## Performance Optimizations

### Database Indexes

**Decisions**:
1. Unique index on `(voting_session_id, associate_cpf)`
2. Index on foreign keys (agenda_id, session_id)
3. Index on `(status, end_time, result_sent)` for expired sessions query

**Rationale**:
- Prevents duplicate votes
- Faster joins
- Efficient query for scheduled task

### Query Optimization

**Decision**: Custom queries for vote counting

**Implementation**:
```java
@Query("SELECT COUNT(v) FROM Vote v WHERE v.votingSession.id = :sessionId AND v.voteType = 'YES'")
Long countYesVotesBySessionId(@Param("sessionId") Long sessionId);
```

**Rationale**:
- Avoids loading entire vote collection
- Database-level aggregation is faster
- Reduces memory footprint

### Lazy Loading

**Decision**: Use lazy loading for entity relationships

**Rationale**:
- Prevents N+1 query problems
- Loads data only when needed
- Reduces initial query overhead

## API Design

### Versioning Strategy

**Decision**: URI versioning (`/api/v1/`)

**Rationale**:
- Simplest to implement and understand
- Browser-friendly
- Easy to test
- Clear separation between versions

**Alternatives Considered**:
- Header versioning: Less visible, harder to test
- Accept header: Not RESTful
- Query parameter: Pollutes URLs

### Endpoint Structure

**Decision**: Resource-based URLs

```
POST   /api/v1/agendas
GET    /api/v1/agendas/{id}
POST   /api/v1/agendas/{agendaId}/sessions
POST   /api/v1/sessions/{sessionId}/votes
GET    /api/v1/agendas/{agendaId}/sessions/{sessionId}/result
```

**Rationale**:
- RESTful design
- Hierarchical relationships are clear
- Standard HTTP methods (POST, GET)

### Response Codes

**Decision**: Proper HTTP status codes

```
201 Created - Resource created
200 OK - Success
400 Bad Request - Validation error
404 Not Found - Resource not found
503 Service Unavailable - External API error
500 Internal Server Error - Unexpected error
```

## Security Considerations

### Current State

**Decision**: Security abstracted (per requirements)

**Rationale**:
- Exercise requirements stated security can be abstracted
- Focus on business logic and architecture

### Production Recommendations

For production deployment:
1. Add Spring Security with JWT
2. Implement rate limiting (Spring Cloud Gateway or Bucket4j)
3. Use HTTPS/TLS
4. Add input sanitization
5. Implement audit logging
6. Add CORS configuration
7. Encrypt sensitive data (CPF)

## Testing Strategy

### Unit Tests

**Decision**: Mockito for service layer tests

**Rationale**:
- Fast execution
- Isolated from infrastructure
- Easy to maintain

### Integration Tests

**Decision**: MockMvc for controller tests

**Rationale**:
- Tests full request/response cycle
- No need to start server
- Fast and reliable

### Test Database

**Decision**: H2 in-memory for tests

**Rationale**:
- Fast test execution
- No external dependencies
- Auto-cleanup between tests

**Trade-off**: Dialect differences from PostgreSQL (acceptable for this use case)

## Scalability Considerations

### Horizontal Scaling

**Current**: Application is stateless and can be scaled horizontally

**Requirements**:
- Load balancer (Nginx, AWS ALB)
- Session affinity not required
- Database connection pooling configured

### Vertical Scaling

**Database**: 
- Connection pool sizing (HikariCP)
- Read replicas for vote counting queries

**Application**:
- JVM tuning for high-throughput scenarios
- Consider virtual threads for I/O operations

### High Volume Scenarios

For 100,000+ votes:

1. **Database**:
   - Add read replicas
   - Partition votes table by session_id
   - Consider materialized views for results

2. **Application**:
   - Implement caching (Redis) for hot data
   - Use batch inserts if applicable
   - Rate limiting per session

3. **Kafka**:
   - Increase partitions for parallel processing
   - Configure retention policies

## Monitoring and Observability

### Health Checks

**Decision**: Spring Actuator endpoints

**Endpoints**:
- `/actuator/health` - Overall health
- `/actuator/metrics` - Application metrics

### Logging

**Decision**: Structured logging with SLF4J

**Levels**:
- INFO: Business events
- DEBUG: Technical details
- ERROR: Exceptions

**Best Practices**:
- Mask sensitive data (CPF)
- Include context (IDs, timestamps)
- Use correlation IDs for tracing

### Metrics

**Recommendations**:
- Prometheus for metrics collection
- Grafana for visualization
- Track: request rate, error rate, latency, database connections

## Future Improvements

### Short Term
1. Add Flyway/Liquibase for database migrations
2. Implement caching with Redis
3. Add comprehensive performance tests (Gatling)
4. Implement distributed tracing (Jaeger/Zipkin)

### Medium Term
1. Add GraphQL endpoint for flexible queries
2. Implement WebSocket for real-time updates
3. Add event sourcing for audit trail
4. Multi-region deployment

### Long Term
1. Microservices split (if needed)
2. Event-driven architecture with Kafka Streams
3. CQRS for read/write optimization
4. Advanced analytics and reporting

## Conclusion

These architectural decisions prioritize:
1. **Simplicity**: Easy to understand and maintain
2. **Reliability**: Proper error handling and data consistency
3. **Scalability**: Designed for high-volume scenarios
4. **Maintainability**: Clean code, good tests, documentation

The architecture is production-ready with clear paths for scaling and evolution.
