package ru.itis.weatherapp.listener;

import java.math.BigDecimal;
import java.util.UUID;

public record CityCreatedEvent(
        UUID uuid,
        BigDecimal latitude,
        BigDecimal longitude

) {
}
