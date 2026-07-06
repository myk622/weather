package com.api.weather.client.dto;

public record GeoLocation(double latitude, double longitude, String resolvedName, String country) {
}
