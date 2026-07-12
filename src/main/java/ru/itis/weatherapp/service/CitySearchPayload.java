package ru.itis.weatherapp.service;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.UUID;

@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, property = "@class")
public record CitySearchPayload(
        UUID id,
        String city,
        String country
) {
}