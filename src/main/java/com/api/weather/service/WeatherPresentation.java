package com.api.weather.service;

import com.api.weather.client.dto.ForecastData;

final class WeatherPresentation {

    private static final String ICON_BASE = "https://basmilius.github.io/meteocons/production/fill/svg/";

    private WeatherPresentation() {
    }

    static String rainLabel(double rainMm) {
        if (rainMm <= 0) {
            return "no rain";
        } else if (rainMm <= 0.25) {
            return "almost no rain";
        } else if (rainMm <= 2.5) {
            return "weak rain";
        } else if (rainMm <= 8.0) {
            return "rain";
        } else {
            return "strong rain";
        }
    }

    static String cloudLabel(double cloudCoverPercent) {
        if (cloudCoverPercent <= 25) {
            return "sunny";
        } else if (cloudCoverPercent <= 65) {
            return "partly cloudy";
        } else if (cloudCoverPercent <= 75) {
            return "cloudy";
        } else {
            return "cloudy/foggy";
        }
    }

    static String iconFor(ForecastData forecast) {
        String rain = rainLabel(forecast.rainMm());
        String cloud = cloudLabel(forecast.cloudCoverPercent());
        boolean isDay = forecast.isDay();
        boolean noRain = rain.equals("no rain") || rain.equals("almost no rain");

        if (forecast.windSpeedKmh() >= 30) {
            return ICON_BASE + "wind.svg";
        }
        if (rain.equals("weak rain") || rain.equals("rain") || rain.equals("strong rain")) {
            return ICON_BASE + "rain.svg";
        }
        if (isDay && cloud.equals("sunny") && rain.equals("no rain")) {
            return ICON_BASE + "clear-day.svg";
        }
        if (!isDay && cloud.equals("sunny") && rain.equals("no rain")) {
            return ICON_BASE + "clear-night.svg";
        }
        if (isDay && (cloud.equals("cloudy") || cloud.equals("cloudy/foggy")) && noRain) {
            return ICON_BASE + "overcast-day.svg";
        }
        if (isDay && cloud.equals("partly cloudy") && noRain) {
            return ICON_BASE + "partly-cloudy-day.svg";
        }
        if (!isDay && (cloud.equals("cloudy") || cloud.equals("cloudy/foggy")) && noRain) {
            return ICON_BASE + "overcast-night.svg";
        }
        if (!isDay && cloud.equals("partly cloudy") && noRain) {
            return ICON_BASE + "partly-cloudy-night.svg";
        }
        return ICON_BASE + "clear-day.svg";
    }
}
