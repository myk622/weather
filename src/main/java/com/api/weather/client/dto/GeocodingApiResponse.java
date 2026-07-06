package com.api.weather.client.dto;

import java.util.List;

public record GeocodingApiResponse(List<Result> results) {
    public record Result(double latitude, double longitude, String name, String country) {
    }
}
