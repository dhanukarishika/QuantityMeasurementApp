# UC18 — Web UI

The Quantity Lab web interface is served by **the existing Spring Boot application**. No Node.js, npm, separate port, or frontend deployment is needed.

## Features

- Responsive desktop and mobile calculator
- Length, weight, volume, temperature category selection
- Compare, convert, add, subtract and divide operations
- Category-specific units and sensible starter values
- Absolute-temperature operations restricted to **compare** and **convert**
- Display results, validation messages and server failures
- Load recent history from the existing JPA REST endpoint
- Health indicator using \`/actuator/health\`
- Accessible form labels, keyboard navigation and screen-reader result announcements
- Safe DOM construction for any user-supplied/history text (no unsafe HTML insertion)

## Architecture

\`\`\`text
Browser (HTML / CSS / JavaScript)
     | same-origin fetch() /api/v1/quantities/*
Spring Boot REST Controller
     |
IQuantityMeasurementService / Quantity<U>
     |
Spring Data JPA adapter -> H2
\`\`\`

Static resource files:

- \`src/main/resources/static/index.html\`
- \`src/main/resources/static/css/quantity-lab.css\`
- \`src/main/resources/static/js/quantity-lab.js\`

There is **no** duplicate calculation engine in JavaScript; the backend is authoritative. The UI does not store private data in browser storage or embed credentials. For production exposure, secure the APIs and persistence appropriately.

## Run locally

\`\`\`bash
git switch develop
git pull origin develop
mvn clean test
mvn spring-boot:run
\`\`\`

Open http://localhost:8080/ . Swagger remains at http://localhost:8080/swagger-ui.html.

Quick smoke check: select Length → Compare, use 1 FEET and 12 INCHES, click **Compare quantities**. The result should be **Equal** and a new row should appear in history. Switch to Temperature to verify that only Compare and Convert are enabled. Test conversion and an addition, then refresh the page and confirm history is loaded while the Spring Boot process remains running.

## Automated verification

\`\`\`bash
mvn -Dtest=QuantityWebUiTest test
mvn clean verify
\`\`\`

UC18 adds a Spring MockMvc test to verify that the new entry point and static assets are served by the Spring Boot application and existing APIs remain accessible. This is not an automated visual-browser or end-to-end JavaScript test.
