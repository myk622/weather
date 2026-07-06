package com.api.weather.service;

import com.api.weather.entity.City;

public sealed interface AddCityResult {
    record Success(City city) implements AddCityResult {
    }

    record Duplicate() implements AddCityResult {
    }

    record CityNotFound() implements AddCityResult {
    }

    record InvalidInput() implements AddCityResult {
    }
}
