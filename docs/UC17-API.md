# UC17 — Spring Boot REST + Spring Data JPA

This branch builds on `feature/UC16-JDBCPersistence`. Previous Java APIs and unit tests remain available; the Spring Boot application is the new entry point.

## Build and run

Requires Java 17 and Maven 3.6+.

```bash
mvn clean test
mvn clean package
mvn spring-boot:run
```

The Spring entry point is `com.apps.quantitymeasurement.QuantityMeasurementApplication`.

The default development configuration uses an **in-memory H2 database** (history resets when the Spring Boot process restarts). The UC16 JDBC file-backed database remains available for the legacy standalone application, but Spring uses JPA.

## APIs

Base URL: `http://localhost:8080/api/v1/quantities`

| Method | Path | Purpose |
|---|---|---|
| POST | `/compare` | Compare two quantities |
| POST | `/convert?targetUnit=INCHES` | Convert quantity |
| POST | `/add?targetUnit=FEET` | Add quantities |
| POST | `/subtract?targetUnit=FEET` | Subtract quantities |
| POST | `/divide` | Divide quantities |
| GET | `/history` | Full operation history |
| GET | `/history/{id}` | Find record |
| GET | `/history/operation/ADD` | Filter by operation |
| GET | `/history/type/LengthUnit` | Filter by category |
| GET | `/history/errored` | Failed operations |
| GET | `/count/COMPARE` | Count comparisons |

Sample request:

```bash
curl -i -X POST 'http://localhost:8080/api/v1/quantities/compare' \
  -H 'Content-Type: application/json' \
  -d '{"thisQuantityDTO":{"value":1.0,"unit":"FEET","measurementType":"LengthUnit"},"thatQuantityDTO":{"value":12.0,"unit":"INCHES","measurementType":"LengthUnit"}}'
```

Addition:

```bash
curl -i -X POST 'http://localhost:8080/api/v1/quantities/add?targetUnit=INCHES' \
  -H 'Content-Type: application/json' \
  -d '{"thisQuantityDTO":{"value":1.0,"unit":"FEET","measurementType":"LengthUnit"},"thatQuantityDTO":{"value":12.0,"unit":"INCHES","measurementType":"LengthUnit"}}'
```

A syntactically valid operation with an invalid unit, incompatible category, divide-by-zero or unsupported absolute temperature arithmetic is recorded as an error and returns HTTP 400. Missing/invalid JSON fields return a structured validation error.

## Developer endpoints

- [Swagger UI](http://localhost:8080/swagger-ui.html)
- [OpenAPI JSON](http://localhost:8080/v3/api-docs)
- [H2 console](http://localhost:8080/h2-console), JDBC URL `jdbc:h2:mem:quantitymeasurementdb`, user `sa`, blank password
- [Actuator health](http://localhost:8080/actuator/health)
- [Actuator metrics](http://localhost:8080/actuator/metrics)

## Persistence design

The new JPA entity `QuantityMeasurementJpaEntity` contains queryable metadata (operation, category, timestamp, error state) and a serialized snapshot of the immutable legacy record to ensure lossless UC15 compatibility. `QuantityMeasurementJpaAdapter` implements `IQuantityMeasurementRepository` and is injected into the existing service. No legacy unit arithmetic rules were rewritten.

The old raw JDBC repository is retained for UC16 regression tests, but Spring REST uses the JPA adapter. This keeps the separate UC16 work demonstrable while moving the active HTTP application to JPA.

## Deployment notes

Production properties under `application-prod.properties` require database connection credentials supplied by environment variables. A suitable MySQL JDBC driver must be added before using the production MySQL profile. No authentication is enabled in UC17 because the assignment marks Spring Security as optional; do not expose the development service publicly without securing it.

## Testing

Run the dedicated tests:

```bash
mvn -Dtest=QuantityRestControllerTest test
mvn -Dtest=QuantitySpringIntegrationTest test
mvn clean verify
```

The GitHub Actions workflow also attempts Maven verification on every push to this feature branch. Never merge to `dev` based on an unverified build.
