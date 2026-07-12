package ru.itis.weatherapp.listener;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record CityWeatherInfo(
        BigDecimal latitude,
        BigDecimal longitude,
        CurrentWeather currentWeather,
        HourlyWeather hourlyWeather,
        DailyWeather dailyWeather
) {

    public record CurrentWeather(
             OffsetDateTime time,
             Integer humidityPercentage,
             BigDecimal windSpeed,
             BigDecimal windDirection,
            BigDecimal temperature,
            Integer weatherCode
    ){}

    public record HourlyWeather(
            List<OffsetDateTime> time,
            List<BigDecimal> temperature,
            List<Integer> weatherCode
    ) {}

    public record DailyWeather(
            List<OffsetDateTime> time,
            List<BigDecimal> temperatureMax,
            List<Integer> weatherCode
    ){}
}
