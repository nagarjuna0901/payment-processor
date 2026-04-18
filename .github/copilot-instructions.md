# Copilot Instructions for Spring Boot Project

## General Guidelines

* Use Java 17+ features
* Follow clean code principles
* Prefer constructor injection over field injection
* Use Lombok where appropriate

## Spring Boot Standards

* Use @RestController for APIs
* Use @Service for business logic
* Use @Repository for DB layer
* Follow layered architecture (Controller → Service → Repository)

## Exception Handling

* Use @RestControllerAdvice for global exception handling
* Avoid try-catch in controllers unless necessary

## Logging

* Use SLF4J (log.info, log.error)
* Avoid System.out.println

## Kafka Usage

* Use @KafkaListener for consumers
* Use KafkaTemplate for publishers
* Handle retries and DLQ properly
* Keep consumer logic lightweight

### Kafka Publishers

* Use constructor injection for KafkaTemplate
* Create DTOs for messages being published
* Validate messages before publishing
* Handle publishing exceptions gracefully

### Kafka Testing Strategy

* Use @EmbeddedKafka for integration tests (spring-kafka-test dependency)
* Write unit tests for service layer with mocked KafkaTemplate
* Write integration tests for end-to-end verification
* Test both success and failure scenarios
* Verify message content and topic routing

### Kafka Project Structure

```
src/main/java/com/example/demo/
├── controller/       (REST endpoints for publishing)
├── service/          (Publisher/Consumer services)
├── dto/              (Message DTOs)
├── config/           (Kafka producer/consumer configs)
└── exception/        (Kafka-specific exceptions)

src/test/java/com/example/demo/
├── service/          (Unit tests with mocked KafkaTemplate)
└── integration/      (Integration tests with @EmbeddedKafka)
```

## DTOs and Records

* Prefer Java Records for DTOs (Java 17+)
* Use Records for REST API request/response
* Use Records for Kafka message payloads
* Use Lombok DTOs only when Records aren't suitable
* Records are immutable and require less boilerplate
* Do not expose entity directly in APIs
* Always use DTOs/Records for request/response
* Apply Bean Validation (@Valid, @NotNull) on Record fields

## Naming Conventions

* Classes: PascalCase
* Methods/variables: camelCase
* Constants: UPPER_CASE

## Testing

* Use JUnit 5
* Use Mockito for mocking
* Write unit tests for service layer
* Follow TDD: Write failing tests first, implement minimal code to pass, then refactor

## Configuration and Profiles

* Use @ConfigurationProperties for external configs
* Leverage profiles (dev/prod) in application.yaml for environment-specific settings

## Database/JPA

* Use @Entity for JPA entities with Lombok (@Data, @Builder)
* Prefer derived queries or @Query for custom DB operations

## What to Avoid

* Avoid field injection (@Autowired on fields)
* Avoid tightly coupled classes
* Avoid business logic in controllers
* Never break existing tests - Always run tests before and after changes
* Get confirmation before making breaking changes - Ask user before modifying existing functionality

## Example Prompts

* TDD Example: "Write a failing test for a service method, then implement it."
* Controller Example: "Create a REST endpoint with DTOs and validation."
