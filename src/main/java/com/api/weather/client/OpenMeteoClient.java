package com.api.weather.client;

import com.api.weather.client.dto.ForecastApiResponse;
import com.api.weather.client.dto.ForecastData;
import com.api.weather.client.dto.GeoLocation;
import com.api.weather.client.dto.GeocodingApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Optional;

@Component
public class OpenMeteoClient {

    private static final Logger log = LoggerFactory.getLogger(OpenMeteoClient.class);
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final RestClient restClient;

    public OpenMeteoClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(TIMEOUT);
        requestFactory.setReadTimeout(TIMEOUT);
        this.restClient = builder.requestFactory(requestFactory).build();
    }

    public Optional<GeoLocation> geocode(String cityName) {
        try {
            GeocodingApiResponse response = restClient.get()
                    .uri("https://geocoding-api.open-meteo.com/v1/search?name={name}&count=1&language=en&format=json", cityName)
                    .retrieve()
                    .body(GeocodingApiResponse.class);

            if (response == null || response.results() == null || response.results().isEmpty()) {
                return Optional.empty();
            }

            GeocodingApiResponse.Result result = response.results().get(0);
            return Optional.of(new GeoLocation(result.latitude(), result.longitude(), result.name(), result.country()));
        } catch (RestClientException e) {
            log.warn("Geocoding failed for '{}': {}", cityName, e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<ForecastData> fetchCurrentConditions(double latitude, double longitude) {
        try {
            ForecastApiResponse response = restClient.get()
                    .uri("https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,relative_humidity_2m,is_day,rain,cloud_cover,wind_speed_10m",
                            latitude, longitude)
                    .retrieve()
                    .body(ForecastApiResponse.class);

            if (response == null || response.current() == null) {
                return Optional.empty();
            }

            ForecastApiResponse.Current current = response.current();
            return Optional.of(new ForecastData(
                    current.temperature_2m(),
                    current.rain(),
                    current.cloud_cover(),
                    current.wind_speed_10m(),
                    current.is_day() == 1));
        } catch (RestClientException e) {
            log.warn("Forecast fetch failed for lat={}, lon={}: {}", latitude, longitude, e.getMessage());
            return Optional.empty();
        }
    }
}
