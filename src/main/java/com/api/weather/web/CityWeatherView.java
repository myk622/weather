package com.api.weather.web;

public record CityWeatherView(
        long id,
        String title,
        String country,
        boolean available,
        Double temperatureC,
        Double windSpeedKmh,
        String rainLabel,
        String cloudLabel,
        Boolean isDay,
        String iconUrl
) {

    public static CityWeatherView unavailable(long id, String title, String country) {
        return new CityWeatherView(id, title, country, false, null, null, null, null, null, null);
    }
}
