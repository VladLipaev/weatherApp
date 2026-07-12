package ru.itis.weatherapp.client;


import java.math.BigDecimal;
import java.util.UUID;

public record UpdateWeatherMessage(
        UUID uuid,
        BigDecimal latitude,
        BigDecimal longitude
) {
}
