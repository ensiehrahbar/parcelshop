# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build and Run Commands

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun

# Run all tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.bettermile.parcelshop.repository.ParcelRepositoryTest"

# Run a specific test method
./gradlew test --tests "com.bettermile.parcelshop.repository.ParcelRepositoryTest.testCreateParcel"
```

## Architecture

This is a Spring Boot 4.0 microservice written in Kotlin for managing parcel deliveries.

### Key Components

- **REST API**: Base path `/api/v1`, currently exposes `GET /parcels` and `POST /parcels`
- **Data Layer**: Uses Spring Data JPA with `CrudRepository` pattern
- **Database**: Flyway migrations in `src/main/resources/db/migration/`
- **Startup Data**: `AppStartupRunner` seeds sample parcels on application start

### Domain Model

- **Parcel**: Core entity with `parcelNumber`, `deliveryDate` (YYYYMMDD format), `deliveryState` enum, and one-to-one `Address`
- **Address**: Contains `street`, `zip`, `number`, `consignee`
- **DeliveryState**: Enum with values `READY_FOR_DELIVERY`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`

### Package Structure

All main code is under `com.bettermile.parcelshop`:
- `controller/` - REST endpoints
- `model/` - JPA entities and enums
- `repository/` - Spring Data repositories
- `service/` - Business logic
- `util/` - Logging utilities

## Testing

Tests use `@SpringBootTest` with JUnit 5. HTTP requests can also be tested manually using `test.http` file with any HTTP client.
