# Weather Station - Spring Boot backend

Java 17, Spring Boot 3.3, PostgreSQL 16 + PostGIS, Hibernate Spatial, Apache POI.

## Run
1. `docker compose up -d`            # PostGIS database on :5432
2. `mvn spring-boot:run`             # API on :8080
3. Open http://localhost:8080/ (dashboard) and http://localhost:8080/swagger-ui.html (API)

## Patterns
Observer (MeasurementSubject + Webhook/Sse observers) - Strategy (CSV/XLS/JSON export) -
Factory (ObserverFactory, SensorFactory) - Adapter (SensorDriver / SimulatedSensorDriver) -
Facade (StationFacade) - Repository (Spring Data) - Singleton (Spring beans) - DTO.
