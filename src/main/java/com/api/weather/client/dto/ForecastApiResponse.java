package com.api.weather.client.dto;

public record ForecastApiResponse(Current current) {
    public record Current(double temperature_2m, double rain, double cloud_cover,
                           double wind_speed_10m, int is_day) {
    }
}
