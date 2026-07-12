package ru.itis.weatherapp.service;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import ru.itis.weatherapp.listener.CityWeatherInfo;

import java.math.BigDecimal;
import java.util.UUID;

@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, property = "@class")
public record CityCurrentPayload(
        UUID id,
        String city,
        String country,
        BigDecimal latitude,
        BigDecimal longitude,
        CityWeatherInfo.CurrentWeather currentWeather
) {
}
