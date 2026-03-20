# Weather

`Weather` is a Spring Boot web application for tracking a small list of cities and viewing their current weather conditions. The UI is rendered with Thymeleaf, city records are stored in MySQL, and live weather data is fetched from the Open-Meteo geocoding and forecast APIs.

## What the app does

- Shows all saved cities on the main page.
- Fetches current weather data for each saved city when the page is opened.
- Lets the user add a new city by name.
- Lets the user remove a city from the database.

## Stack

- Java 21 in [`pom.xml`](/home/mtolstov/Desktop/Personal_projects/weather/pom.xml)
- Spring Boot 3
- Spring Web
- Thymeleaf
- Spring Data JPA
- MySQL
- Docker Compose

## How weather data is fetched

The application uses Open-Meteo in two steps:

1. Geocoding request to resolve a city name into latitude and longitude.
2. Forecast request to load current temperature, rain, cloud cover, wind speed, and day/night status.

This logic is implemented in [`Weather.java`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/java/com/api/weather/infoW/Weather.java).

## Run locally

### Prerequisites

- Java 21
- Maven, or use the included Maven Wrapper (`./mvnw`)
- A running MySQL instance

### Configuration

Base configuration lives in [`application.properties`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/resources/application.properties).

Local development configuration lives in [`application-dev.properties`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/resources/application-dev.properties).

Current behavior:

- Default config uses environment variables:
  - `SPRING_DATASOURCE_URL`
  - `SPRING_DATASOURCE_USERNAME`
  - `SPRING_DATASOURCE_PASSWORD`
- The `dev` profile uses hardcoded local values and runs on port `8082`.
- The default profile runs on port `8081`.

Before running locally, update the database credentials to match your own environment. The repository currently contains concrete values in tracked config files, but they should be treated as local examples, not safe defaults.

### Start the app

Run with the `dev` profile:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

If you prefer system Maven:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

After startup, open:

- `http://localhost:8082` when running with the `dev` profile
- `http://localhost:8081` when running with the default profile

## Run with Docker Compose

The repository includes [`compose.yaml`](/home/mtolstov/Desktop/Personal_projects/weather/compose.yaml) with three services:

- `db` for MySQL
- `phpmyadmin` for database inspection
- `app` for the Spring Boot application

Exposed ports:

- App: `8081`
- MySQL: `3308` on the host mapped to `3306` in the container
- phpMyAdmin: `8080`

Start everything:

```bash
docker compose up --build
```

Stop everything:

```bash
docker compose down
```

Expected flow:

- `db` starts first and provides the MySQL database.
- `app` connects to `db` through Docker networking.
- `phpmyadmin` connects to the same database container for inspection.

Note: the Docker setup runs the application on port `8081` and injects datasource settings through environment variables.

## HTTP routes

- `GET /` - show all saved cities with current weather
- `GET /add_city` - show the form for adding a city
- `POST /add_city` - validate and save a city
- `GET /remove/{city}` - delete a city by id

These routes are handled in [`MainController.java`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/java/com/api/weather/controllers/MainController.java).

## Project structure

- [`WeatherApplication.java`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/java/com/api/weather/WeatherApplication.java) - Spring Boot entry point
- [`MainController.java`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/java/com/api/weather/controllers/MainController.java) - page routes and add/remove actions
- [`Cities.java`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/java/com/api/weather/DB_tabels/Cities.java) - JPA entity for stored cities
- [`CitiesRepository.java`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/java/com/api/weather/repository/CitiesRepository.java) - database access layer
- [`Weather.java`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/java/com/api/weather/infoW/Weather.java) - Open-Meteo integration and weather mapping
- [`main.html`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/resources/templates/main.html) - main weather dashboard
- [`add_city.html`](/home/mtolstov/Desktop/Personal_projects/weather/src/main/resources/templates/add_city.html) - city creation form

## Known limitations and notes

- There are currently no automated tests in the repository.
- Weather data is fetched synchronously for each saved city when the main page loads.
- The application depends on external Open-Meteo APIs being available.
- Credentials are currently committed in local config and Docker Compose files; replace them with your own values before using the project outside a local test environment.
- [`Dockerfile`](/home/mtolstov/Desktop/Personal_projects/weather/Dockerfile) currently uses a Java 17 base image, while [`pom.xml`](/home/mtolstov/Desktop/Personal_projects/weather/pom.xml) targets Java 21. This mismatch should be resolved before relying on the container image in production-like environments.

## Verification notes

- The README content was aligned with the current repository files and config values.
- Maven Wrapper execution was not fully validated in this environment because sandboxed execution was blocked when it tried to write into `~/.m2`.
