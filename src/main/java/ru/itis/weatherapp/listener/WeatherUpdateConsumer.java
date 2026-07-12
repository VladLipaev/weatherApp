package ru.itis.weatherapp.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.itis.weatherapp.client.UpdateWeatherMessage;
import ru.itis.weatherapp.config.RabbitMQConfig;
import ru.itis.weatherapp.service.CityService;

@Component
@Slf4j
@RequiredArgsConstructor
public class WeatherUpdateConsumer {

    private final WeatherClient weatherClient;
    private final CityService cityService;

    @RabbitListener(queues = RabbitMQConfig.WEATHER_UPDATE_QUEUE)
    public void handleWeatherUpdate(UpdateWeatherMessage message) {
        log.info("Получена задача на обновление погоды lat: {}, long: {}", message.latitude(), message.longitude());
        try {
            try{
                Thread.sleep(3000);
            }
            catch (Exception ex){

            }
            WeatherClientCityResponse response = weatherClient.updateWeatherForCity(message);
            CityWeatherInfo weatherInfo = response.toCityWeatherInfo();

            cityService.addCityWeatherInfo(message.uuid(), weatherInfo);
        } catch (Exception e) {
            log.error("Непредвиденная ошибка при запросе на погодное апи (lat: {}, lon: {})",
                    message.latitude(), message.longitude(), e);
        }
    }
}