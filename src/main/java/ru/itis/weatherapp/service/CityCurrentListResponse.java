package ru.itis.weatherapp.service;

import java.util.List;

public record CityCurrentListResponse(List<CityCurrentPayload> cities) {}