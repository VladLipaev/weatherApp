package ru.itis.weatherapp.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.itis.weatherapp.client.UpdateWeatherMessage;
import ru.itis.weatherapp.config.RabbitMQConfig;
import ru.itis.weatherapp.controller.dto.NewCityPayload;

@Component
@RequiredArgsConstructor
@Slf4j
public class WeatherListener {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleCityCreated(CityCreatedEvent cityCreatedEvent){
        log.info("город создан, отправляем задачу на обновление погоды");

        UpdateWeatherMessage updateWeatherMessage = new UpdateWeatherMessage(
                cityCreatedEvent.uuid(),
                cityCreatedEvent.latitude(),
                cityCreatedEvent.longitude());

        rabbitTemplate.convertAndSend("", RabbitMQConfig.WEATHER_UPDATE_QUEUE, updateWeatherMessage);

        log.info("сообщение отправлено в очередь: {}", RabbitMQConfig.WEATHER_UPDATE_QUEUE);
    }

}
