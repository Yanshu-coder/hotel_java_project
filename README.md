# CSC8104 Hotel Service — Java / Quarkus

This is a Java-only Hotel REST API project draft. There is no React frontend because the coursework is assessed as a Quarkus REST service; Swagger UI is the interactive API client.

## Required environment
- JDK 17 installed (the university tutorial specifies Java 17).
- Maven installed and available as `mvn`.
- Git.
- The project POM is aligned with the university Quickstart v1.0.4 baseline: Quarkus 2.10.3.Final and compiler release 11. Do not upgrade the Quarkus version without checking the module's current starter and demonstrator guidance.

## Run locally (Windows PowerShell)
1. Extract the ZIP.
2. Open PowerShell in the folder containing `pom.xml`.
3. Check `java -version` and `mvn -version`.
4. Start the application: `mvn compile quarkus:dev -D"net.bytebuddy.experimental"`
5. Open Swagger UI: http://localhost:8080/q/swagger-ui
6. Run tests in another terminal: `mvn test`

The H2 URL is the university tutorial's local TCP in-memory configuration for DBeaver. The H2 TCP server may need the quickstart `Application.java` main class from the official starter to be active for DBeaver access. The app itself uses JPA; do not access H2 directly from REST resources.

## Main Hotel API endpoints
- `POST /customers`, `GET /customers`
- `POST /hotels`, `GET /hotels`
- `POST /bookings`, `GET /bookings`
- `GET /customers/{customerId}/bookings`
- `DELETE /bookings/{id}`
- Part 2: `DELETE /customers/{id}`, `DELETE /hotels/{id}`
- Part 2: `POST /guest-bookings`

Example customer JSON:
```json
{"name":"Asha","email":"asha@example.org","phoneNumber":"07123456789"}
```
Example hotel JSON:
```json
{"name":"Hilton","phoneNumber":"07123456780","postcode":"AB1234"}
```
Example booking JSON:
```json
{"customer":{"id":1},"hotel":{"id":1},"date":"2027-01-30"}
```

## Part 3 TravelAgent API
- `POST /travelagent/bookings`
- `GET /travelagent/bookings`
- `GET /travelagent/bookings/customer/{customerId}`
- `DELETE /travelagent/bookings/{id}`

Set `TAXI_API_URL`, `FLIGHT_API_URL`, `TAXI_CUSTOMER_ID`, and `FLIGHT_CUSTOMER_ID` environment variables before using Part 3. The peer-service payload/response contract is an assumption until checked against classmates' Swagger documentation. For example:
```json
{"customerId":1,"hotelId":1,"taxiId":1,"flightId":1,"date":"2027-01-30"}
```

## Required university starter-project step
The CSC8104 coursework explicitly requires building on the Contacts-Swagger Quickstart release v1.0.4, not creating a new project from scratch. Copy the contents of this package's `src/main/java/uk/ac/newcastle/enterprisemiddleware/hotel`, `src/main/java/uk/ac/newcastle/enterprisemiddleware/travelagent`, and tests into the corresponding packages in your private university quickstart repository. Keep the official starter's `pom.xml` and merge dependencies only if missing. Keep the official `.mvn` directory, `mvnw`, `mvnw.cmd`, original contact classes and web resources, `Application.java`, Docker files, and existing tests. This package includes the `.s2i/environment` deployment file and a copy of the tutorial H2 `Application.java`; compare with your release before merging to avoid overwriting starter changes.

Official starter: https://github.com/NewcastleComputingScience/CSC8104-Quarkus/releases/tag/v1.0.4
Official coursework: https://github.com/NewcastleComputingScience/CSC8104-Quarkus-Specification/blob/main/coursework.asciidoc
Hotel user stories: https://github.com/NewcastleComputingScience/CSC8104-Quarkus-Specification/blob/main/stories/hotel.asciidoc
Tutorial: https://github.com/NewcastleComputingScience/CSC8104-Quarkus-Specification/blob/main/tutorial.asciidoc
