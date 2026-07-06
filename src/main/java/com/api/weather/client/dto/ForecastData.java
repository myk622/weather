package com.api.weather.client.dto;

public record ForecastData(double temperatureC, double rainMm, double cloudCoverPercent,
                            double windSpeedKmh, boolean isDay) {
}
