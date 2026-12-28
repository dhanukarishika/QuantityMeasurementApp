# Quantity Measurement App

A Java 17 project developed through **18 incremental use cases**, from basic equality checks to a **Spring Boot REST API backed by Spring Data JPA**.

The project demonstrates object-oriented design, TDD, unit conversion, generic programming, SOLID principles, layered architecture, JDBC, Spring Boot, REST APIs, database persistence, and web user-interface development.

## Repository structure and Git workflow

- **`main`** — project documentation only (this README).
- **`develop`** — integrated Java project with all 18 use cases.
- **`feature/UC1-...` through `feature/UC18-...`** — individual use-case checkpoints.

**Important:** Source code is intentionally located on `develop`, not on `main`. Clone and switch to `develop` to run the application. The old `dev` branch has been replaced by `develop`.

## All 18 use cases (in required order)

| Use case | Scope | GitHub link |
|---|---|---|
| UC1 | Feet measurement equality | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC1-FeetEquality) |
| UC2 | Feet & inches measurement equality | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC2-FeetInchesEquality) |
| UC3 | Generic length class (DRY) | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC3-GenericLength) |
| UC4 | Yards and centimeters | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC4-ExtendedUnitSupport) |
| UC5 | Unit-to-unit length conversion | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC5-UnitToUnitConversion) |
| UC6 | Length addition | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC6-LengthAddition) |
| UC7 | Explicit target-unit addition | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC7-TargetUnitAddition) |
| UC8 | Standalone length-unit enum | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC8-StandaloneLengthUnit) |
| UC9 | Weight equality, conversion & addition | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC9-WeightMeasurements) |
| UC10 | Generic Quantity&lt;U&gt; and IMeasurable | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC10-GenericQuantity) |
| UC11 | Volume measurements | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC11-VolumeMeasurements) |
| UC12 | Subtraction & division | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC12-SubtractionDivision) |
| UC13 | Centralized arithmetic logic | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC13-CentralizedArithmetic) |
| UC14 | Temperature units | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC14-TemperatureMeasurements) |
| UC15 | N-tier architecture | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC15-NTierArchitecture) |
| UC16 | JDBC persistence | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC16-JDBCPersistence) |
| UC17 | Spring Boot REST API and JPA | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC17-SpringBootREST-JPA) |
| UC18 | Responsive Web UI for calculations and history | [View feature branch](https://github.com/dhanukarishika/QuantityMeasurementApp/tree/feature/UC18-WebUI) |

GitHub's branch selector can sort alphabetically or by recently updated branches, so UC18 may appear above UC1. The **table above is the correct use-case sequence**; do not use the branch dropdown as a syllabus index.

## Technology stack

- Java 17 and Maven
- JUnit 5, Mockito, Spring Boot Test and MockMvc
- Spring Boot 3, Spring MVC and embedded Tomcat
- Spring Data JPA / Hibernate
- H2 development database; JDBC + HikariCP in the UC16 implementation
- Bean Validation and REST exception handling
- Swagger/OpenAPI and Spring Boot Actuator
- Responsive HTML/CSS/JavaScript Web UI, served by Spring Boot

## Run the project

```bash
git clone https://github.com/dhanukarishika/QuantityMeasurementApp.git
cd QuantityMeasurementApp
git switch develop

mvn clean test
mvn clean package
mvn spring-boot:run
```

Run commands from the project root, which contains `pom.xml`. By default the Spring Boot server starts on **http://localhost:8080**.

Check the application:

- **Web UI: http://localhost:8080/** — UC18 calculator and recent activity history

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI specification: http://localhost:8080/v3/api-docs
- Actuator health: http://localhost:8080/actuator/health
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:quantitymeasurementdb`
  - Username: `sa`
  - Password: blank

Development history uses an **in-memory** H2 database; records do not persist across application restarts. Earlier UC16 code provides an alternative file-backed JDBC repository.

## UC18 — Interactive Web Interface

After starting Spring Boot, open **http://localhost:8080/** to use the web interface. It offers:

- Length, weight, volume and temperature categories.
- Equality comparison, unit conversion, addition, subtraction and division (where supported by the backend).
- Result explanations, category-specific unit selectors and client-side numeric validation.
- Operation history from the existing JPA-backed REST API, plus connection status.
- Responsive layouts for desktop and mobile, with accessible form controls.

The frontend uses plain HTML, CSS and JavaScript and is served from `src/main/resources/static/`. No separate frontend server or npm installation is required. Temperature supports comparison/conversion, not arithmetic on absolute temperatures.

See [UC18 Web UI guide](https://github.com/dhanukarishika/QuantityMeasurementApp/blob/feature/UC18-WebUI/docs/UC18-WebUI.md) for testing steps. The dedicated GitHub Actions workflow and Spring MockMvc tests verify resource delivery; manually verify browser interactions on your Mac.

## REST API

Base URL: `http://localhost:8080/api/v1/quantities`

| HTTP | Endpoint | Description |
|---|---|---|
| POST | `/compare` | Equality across compatible units |
| POST | `/convert` | Convert to another compatible unit |
| POST | `/add` | Add measurements |
| POST | `/subtract` | Subtract measurements |
| POST | `/divide` | Obtain a dimensionless ratio |
| GET | `/history` | Retrieve operation history |
| GET | `/history/{id}` | Retrieve a single operation |
| GET | `/history/operation/{operation}` | Filter by operation |
| GET | `/history/type/{type}` | Filter by measurement type |
| GET | `/history/errored` | Retrieve failed operations |
| GET | `/count/{operation}` | Count operations |

### Sample REST request

```bash
curl -X POST http://localhost:8080/api/v1/quantities/compare \
  -H 'Content-Type: application/json' \
  -d '{
    "thisQuantityDTO": {
      "value": 1.0,
      "unit": "FEET",
      "measurementType": "LengthUnit"
    },
    "thatQuantityDTO": {
      "value": 12.0,
      "unit": "INCHES",
      "measurementType": "LengthUnit"
    }
  }'
```

Expected: JSON containing `"resultString": "true"` and `"error": false`.

## Testing

Run all existing tests:

```bash
mvn clean verify
```

To test only the Spring REST layer:

```bash
mvn -Dtest=QuantityRestControllerTest test
mvn -Dtest=QuantitySpringIntegrationTest test
```

The repository includes a GitHub Actions Maven workflow for UC17. See [the UC17 API and development guide](https://github.com/dhanukarishika/QuantityMeasurementApp/blob/develop/docs/UC17-API.md) for additional examples.

## Project design

```text
Browser Web UI (UC18)
       |
Spring Boot Application
       |
REST Controller (JSON / XML + validation)
       |
Service Layer (measurement business logic)
       |
Generic Quantity<U extends IMeasurable>
       |
Spring Data JPA repository
       |
H2 database
```

`Quantity<U>` supports length, weight and volume; temperature conversion uses offset-based formulas and disallows unsupported absolute-temperature arithmetic. Earlier use-case classes and tests are preserved for compatibility.

## Development notes

- Each UC is developed on its own feature branch, then integrated into `develop`.
- Commit messages use the prefix `[Rishika Dhanuka]:`.
- `main` intentionally contains **only this README**.
- For classroom submissions, use the individual branch URLs in the ordered UC table above.
- The UC17 service does **not** enable authentication by default. It is intended for local study/testing, not public exposure without security.

