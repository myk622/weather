package com.api.weather.service;

import com.api.weather.client.OpenMeteoClient;
import com.api.weather.client.dto.ForecastData;
import com.api.weather.entity.City;
import com.api.weather.web.CityWeatherView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private final OpenMeteoClient openMeteoClient;

    public WeatherService(OpenMeteoClient openMeteoClient) {
        this.openMeteoClient = openMeteoClient;
    }

    @Cacheable(cacheNames = "forecast", key = "#city.id", unless = "#result.available() == false")
    public CityWeatherView fetchWeather(City city) {
        return openMeteoClient.fetchCurrentConditions(city.getLatitude(), city.getLongitude())
                .map(forecast -> toView(city, forecast))
                .orElseGet(() -> {
                    log.warn("Weather unavailable for '{}' (id={})", city.getTitle(), city.getId());
                    return CityWeatherView.unavailable(city.getId(), city.getTitle(), city.getCountry());
                });
    }

    private CityWeatherView toView(City city, ForecastData forecast) {
        return new CityWeatherView(
                city.getId(),
                city.getTitle(),
                city.getCountry(),
                true,
                forecast.temperatureC(),
                forecast.windSpeedKmh(),
                WeatherPresentation.rainLabel(forecast.rainMm()),
                WeatherPresentation.cloudLabel(forecast.cloudCoverPercent()),
                forecast.isDay(),
                WeatherPresentation.iconFor(forecast));
    }
}
