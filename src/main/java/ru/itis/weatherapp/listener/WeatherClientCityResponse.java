package ru.itis.weatherapp.listener;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public record WeatherClientCityResponse(
        @JsonProperty("latitude") BigDecimal latitude,
        @JsonProperty("longitude") BigDecimal longitude,
        @JsonProperty("current") CurrentWeather currentWeather,
        @JsonProperty("hourly") HourlyWeather hourlyWeather,
        @JsonProperty("daily") DailyWeather dailyWeather
        ) {

    public static final Integer HOURS = 24;

    public record CurrentWeather(
            @JsonProperty("time") LocalDateTime time,
            @JsonProperty("relative_humidity_2m") Integer humidityPercentage,
            @JsonProperty("wind_speed_10m") BigDecimal windSpeed,
            @JsonProperty("wind_direction_10m") BigDecimal windDirection,
            @JsonProperty("temperature_2m") BigDecimal temperature,
            @JsonProperty("weather_code") Integer weatherCode
    ){}

    public record HourlyWeather(
            @JsonProperty("time") List<LocalDateTime> time,
            @JsonProperty("temperature_2m") List<BigDecimal> temperature,
            @JsonProperty("weather_code") List<Integer> weatherCode
    ) {}

    public record DailyWeather(
            @JsonProperty("time") List<LocalDate> time,
            @JsonProperty("temperature_2m_max") List<BigDecimal> temperatureMax,
            @JsonProperty("weather_code") List<Integer> weatherCode
    ){

    }

    public CityWeatherInfo.HourlyWeather filterForecastHours(HourlyWeather hourly) {
        OffsetDateTime now = OffsetDateTime.now();
        List<OffsetDateTime> filteredTime = new ArrayList<>();
        List<BigDecimal> filteredTemp = new ArrayList<>();
        List<Integer> filteredCode = new ArrayList<>();

        for (int i = 0; i < hourly.time().size(); i++) {
            OffsetDateTime time = hourly.time().get(i).atOffset(ZoneOffset.UTC);
            if (!time.isBefore(now) && time.isBefore(now.plusHours(WeatherClientCityResponse.HOURS))) {
                filteredTime.add(time);
                filteredTemp.add(hourly.temperature().get(i));
                filteredCode.add(hourly.weatherCode().get(i));
            }
        }

        return new CityWeatherInfo.HourlyWeather(filteredTime, filteredTemp, filteredCode);
    }

    public CityWeatherInfo toCityWeatherInfo() {
        return new CityWeatherInfo(
                latitude,
                longitude,
                new CityWeatherInfo.CurrentWeather(
                        currentWeather.time().atOffset(ZoneOffset.UTC),
                        currentWeather.humidityPercentage(),
                        currentWeather.windSpeed(),
                        currentWeather.windDirection(),
                        currentWeather.temperature(),
                        currentWeather.weatherCode()
                ),
                filterForecastHours(this.hourlyWeather),
                new CityWeatherInfo.DailyWeather(
                        dailyWeather.time().stream().map(time -> time.atStartOfDay().atOffset(ZoneOffset.UTC)).toList(),
                        dailyWeather.temperatureMax(),
                        dailyWeather.weatherCode()
                )
        );
    }

}
