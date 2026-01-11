# ABTS Backend

Spring Boot REST API for ABTS. Frontend stays in the existing HTML/CSS pages.

## Requirements
- Java 17
- Maven
- MySQL 8

## Configure database
Create a database named `abts` and set the env vars if needed:

```
set DB_HOST=localhost
set DB_PORT=3306
set DB_NAME=abts
set DB_USER=root
set DB_PASSWORD=your_password
```

## Run
```
cd backend
mvn spring-boot:run
```

API base URL: `http://localhost:8080/api`

## Main endpoints
- `/api/vehicles`
- `/api/maintenances`
- `/api/faults`
- `/api/accidents`
- `/api/users`
- `/api/reports/summary`
- `/api/reports/open-faults`
- `/api/reports/upcoming-maintenance`
