package ru.itis.weatherapp.listener;

import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriBuilder;
import reactor.core.publisher.Mono;
import ru.itis.weatherapp.client.UpdateWeatherMessage;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class WeatherClient {

    private final WebClient webClient;

    @Retry(name = "weather-exponent")
    public WeatherClientCityResponse updateWeatherForCity(UpdateWeatherMessage message) {
            return webClient.get()
                    .uri(uriBuilder ->
                            uriBuilder
                                    .path("/v1/forecast")
                                    .queryParam("latitude", message.latitude())
                                    .queryParam("longitude", message.longitude())
                                    .queryParam("hourly", "temperature_2m,weather_code")
                                    .queryParam("daily", "temperature_2m_max,weather_code")
                                    .queryParam("current", "relative_humidity_2m,wind_speed_10m,wind_direction_10m,temperature_2m,weather_code")
                                    .queryParam("timezone", "UTC")
                                    .build()
                    )
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, clientResponse ->
                            clientResponse.bodyToMono(String.class)
                                    .defaultIfEmpty("Пустое тело ответа")
                                    .flatMap(errorBody -> Mono.error(new WeatherApiException(
                                            "Ошибка API: статус " + clientResponse.statusCode() + ", тело: " + errorBody
                                    )))
                    )
                    .bodyToMono(WeatherClientCityResponse.class)
                    .block();
    }
}
