package com.api.weather.service;

import com.api.weather.client.OpenMeteoClient;
import com.api.weather.client.dto.GeoLocation;
import com.api.weather.entity.City;
import com.api.weather.repository.CityRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CityService {

    private final CityRepository cityRepository;
    private final OpenMeteoClient openMeteoClient;

    public CityService(CityRepository cityRepository, OpenMeteoClient openMeteoClient) {
        this.cityRepository = cityRepository;
        this.openMeteoClient = openMeteoClient;
    }

    public List<City> findAll() {
        return cityRepository.findAll();
    }

    public AddCityResult addCity(String rawTitle) {
        String title = rawTitle == null ? "" : rawTitle.trim();
        if (title.isEmpty()) {
            return new AddCityResult.InvalidInput();
        }
        if (cityRepository.existsByTitleIgnoreCase(title)) {
            return new AddCityResult.Duplicate();
        }

        return openMeteoClient.geocode(title)
                .map(loc -> (AddCityResult) new AddCityResult.Success(saveCity(title, loc)))
                .orElseGet(AddCityResult.CityNotFound::new);
    }

    private City saveCity(String fallbackTitle, GeoLocation location) {
        String title = location.resolvedName() != null ? location.resolvedName() : fallbackTitle;
        return cityRepository.save(new City(title, location.latitude(), location.longitude(), location.country()));
    }

    public boolean removeCity(long id) {
        if (!cityRepository.existsById(id)) {
            return false;
        }
        cityRepository.deleteById(id);
        return true;
    }
}
