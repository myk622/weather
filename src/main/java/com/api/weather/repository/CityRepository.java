package com.api.weather.repository;

import com.api.weather.entity.City;
import org.springframework.data.repository.ListCrudRepository;

public interface CityRepository extends ListCrudRepository<City, Long> {
    boolean existsByTitleIgnoreCase(String title);
}
