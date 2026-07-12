package ru.itis.weatherapp.service;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import ru.itis.weatherapp.listener.CityWeatherInfo;

import java.util.UUID;

@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, property = "@class")
public record CityDetailedPayload(
        UUID id,
        String city,
        String country,
        CityWeatherInfo weatherInfo
) {
}