package ru.itis.weatherapp.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.itis.weatherapp.client.UpdateWeatherMessage;
import ru.itis.weatherapp.config.RabbitMQConfig;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.repository.CityRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class WeatherScheduler {

    private final CityRepository cityRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedRate = 300000)
    @Transactional(readOnly = true)
    public void scheduleWeatherUpdates() {
        log.info("Запуск планировщика: поиск городов с устаревшей погодой...");
        OffsetDateTime oneHourAgo = OffsetDateTime.now().minusHours(1);
        List<City> staleCities = cityRepository.findStaleCities(oneHourAgo);

        if (staleCities.isEmpty()) {
            log.info("Все города имеют актуальную погоду. Обновление не требуется.");
            return;
        }

        log.info("Найдено городов для обновления: {}", staleCities.size());

        for (City city : staleCities) {
            UpdateWeatherMessage message = new UpdateWeatherMessage(
                    city.getId(),
                    city.getLatitude(),
                    city.getLongitude()
            );

            rabbitTemplate.convertAndSend("", RabbitMQConfig.WEATHER_UPDATE_QUEUE, message);
            log.debug("Задача на обновление погоды для города {} отправлена в очередь", city.getCity());
        }
    }
}