# Weather

`Weather` is a Spring Boot web application for tracking a small list of cities and viewing their current weather conditions. The UI is rendered with Thymeleaf, city records are stored in MySQL, live weather data is fetched from the Open-Meteo geocoding and forecast APIs, and forecasts are cached in-memory to avoid refetching on every page load.

## What the app does

- Shows all saved cities on the main page, with current temperature, wind, rain, and cloud cover.
- Resolves a city name to coordinates and country via Open-Meteo geocoding when it's added.
- Lets the user add a new city by name (rejecting empty input, duplicates, and unknown city names).
- Lets the user remove a city from the database.
- Caches fetched forecasts for a short time so repeated page loads don't hammer the Open-Meteo API.

## Stack

- Java 21 ([`pom.xml`](pom.xml))
- Spring Boot 3.4
- Spring Web, Spring Data JPA, Thymeleaf
- MySQL (`mysql-connector-j`)
- Spring Cache + Caffeine (in-memory forecast cache)
- Docker Compose

## How weather data is fetched

1. **Geocoding** — [`OpenMeteoClient.geocode`](src/main/java/com/api/weather/client/OpenMeteoClient.java) resolves a city name into latitude, longitude, and country via the Open-Meteo geocoding API.
2. **Forecast** — [`OpenMeteoClient.fetchCurrentConditions`](src/main/java/com/api/weather/client/OpenMeteoClient.java) loads current temperature, rain, cloud cover, wind speed, and day/night status.
3. [`WeatherService.fetchWeather`](src/main/java/com/api/weather/service/WeatherService.java) turns that raw data into display-ready labels/icons (see [`WeatherPresentation`](src/main/java/com/api/weather/service/WeatherPresentation.java)) and caches the result per city id for 15 minutes (`forecast` cache, see [Caching](#caching) below). Failed lookups are never cached, so the next page load retries automatically.

Both API calls fail soft: if Open-Meteo is unreachable or returns nothing, the city is shown as "weather unavailable" (or, during add, as "city does not exist") instead of raising an error.

## Caching

Configured in [`application.properties`](src/main/resources/application.properties):

```properties
spring.cache.type=caffeine
spring.cache.cache-names=forecast
spring.cache.caffeine.spec=maximumSize=200,expireAfterWrite=15m
```

The `forecast` cache lives in the server's JVM heap (Caffeine), keyed by city id. It holds at most 200 entries and each entry expires 15 minutes after it's written. It is **not** shared across app instances and is cleared on every restart.

## Run locally

### Prerequisites

- Java 21
- Maven, or use the included Maven Wrapper (`./mvnw`)
- A running MySQL instance with a `weather` database

### Configuration

- [`application.properties`](src/main/resources/application.properties) is the default profile: port `8080`, hardcoded local MySQL credentials as a placeholder. Treat the checked-in credentials as local examples, not safe defaults — replace them (or override via environment variables, e.g. `SPRING_DATASOURCE_URL`/`_USERNAME`/`_PASSWORD`, which take precedence over the file).
- `application-dev.properties` is a **local-only file** (listed in `.gitignore`, not committed) for the `dev` profile. Create it yourself, e.g.:

  ```properties
  spring.application.name=Weather
  server.port=8080

  spring.datasource.url=jdbc:mysql://localhost:3306/weather
  spring.datasource.username=your_user
  spring.datasource.password=your_password
  ```

### Start the app

```bash
./mvnw spring-boot:run 
```

or, with system Maven:

```bash
mvn spring-boot:run 
```

Then open:

- `http://localhost:8080` when running with the default profile

## Run with Docker Compose

[`compose.yaml`](compose.yaml) defines three services:

- `db` — MySQL, credentials and database name come from `.env`.
- `phpmyadmin` — database inspection UI, connects to `db`.
- `weather-app` — the Spring Boot app, built from [`Dockerfile`](Dockerfile) (which expects an already-built `target/Weather-0.0.1-SNAPSHOT.jar`, so run `mvn package` first), configured entirely via `.env`.
- OR image: ghcr.io/myk622/weather:latest

`weather-app` and `phpmyadmin` join an external Docker network named `web` (e.g. a shared reverse proxy) in addition to the internal `weather-net`; the compose file itself does not publish any ports to the host. Add a `ports:` mapping locally, or reach the app through whatever is attached to the `web` network.

Create a `.env` file (also gitignored) next to `compose.yaml`:

```env
SPRING_DATASOURCE_URL=jdbc:mysql://mysql_db_weather:3306/weather
SPRING_DATASOURCE_USERNAME=your_user
SPRING_DATASOURCE_PASSWORD=your_password

MYSQL_ROOT_PASSWORD=your_root_password
MYSQL_DATABASE=weather
```

Build the jar, then start everything:

```bash
mvn -DskipTests package
docker compose up --build
```

Stop everything:

```bash
docker compose down
```

`db` starts first (with a healthcheck), `weather-app` waits for it to be healthy, and `phpmyadmin` connects to the same `db` container for inspection.

## HTTP routes

- `GET /` — show all saved cities with current weather
- `GET /add_city` — show the form for adding a city
- `POST /add_city` — validate, geocode, and save a city
- `GET /remove/{id}` — delete a city by id

Handled in [`MainController.java`](src/main/java/com/api/weather/controllers/MainController.java), which delegates to [`CityService`](src/main/java/com/api/weather/service/CityService.java) (add/remove) and [`WeatherService`](src/main/java/com/api/weather/service/WeatherService.java) (forecast lookup + caching).

## Project structure

- [`WeatherApplication.java`](src/main/java/com/api/weather/WeatherApplication.java) — Spring Boot entry point (`@EnableCaching`)
- [`controllers/MainController.java`](src/main/java/com/api/weather/controllers/MainController.java) — page routes and add/remove actions
- [`service/CityService.java`](src/main/java/com/api/weather/service/CityService.java) — add/remove/list cities, duplicate and validation checks
- [`service/AddCityResult.java`](src/main/java/com/api/weather/service/AddCityResult.java) — sealed result type for `addCity` (`Success`, `Duplicate`, `CityNotFound`, `InvalidInput`)
- [`service/WeatherService.java`](src/main/java/com/api/weather/service/WeatherService.java) — cached forecast lookup per city
- [`service/WeatherPresentation.java`](src/main/java/com/api/weather/service/WeatherPresentation.java) — maps raw forecast numbers to labels/icons
- [`client/OpenMeteoClient.java`](src/main/java/com/api/weather/client/OpenMeteoClient.java) + [`client/dto/`](src/main/java/com/api/weather/client/dto) — Open-Meteo geocoding/forecast HTTP calls and response DTOs
- [`entity/City.java`](src/main/java/com/api/weather/entity/City.java) — JPA entity for stored cities (title, latitude, longitude, country)
- [`repository/CityRepository.java`](src/main/java/com/api/weather/repository/CityRepository.java) — Spring Data repository
- [`web/CityWeatherView.java`](src/main/java/com/api/weather/web/CityWeatherView.java) — view model combining a city with its (possibly unavailable) forecast
- [`templates/main.html`](src/main/resources/templates/main.html), [`templates/add_city.html`](src/main/resources/templates/add_city.html), [`templates/fragments/layout.html`](src/main/resources/templates/fragments/layout.html) — Thymeleaf views
- [`static/css/app.css`](src/main/resources/static/css/app.css) — styling

## Known limitations and notes

- There are currently no automated tests in the repository.
- Weather data is fetched synchronously for each saved city when the main page loads.
- The application depends on external Open-Meteo APIs being available; failures degrade to "unavailable" rather than erroring out.
- `application.properties` still contains a hardcoded MySQL password as a local example — replace it and avoid committing real credentials.
- Cities added before the `country` column existed won't show a country on the main page (the field is simply omitted for them).