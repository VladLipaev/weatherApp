package ru.itis.weatherapp.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String WEATHER_UPDATE_QUEUE = "weather.update.queue";

    @Bean
    public Queue weatherUpdateQueue() {
        return new Queue(WEATHER_UPDATE_QUEUE, true);
    }

    @Bean
    public JacksonJsonMessageConverter messageConverter(){
        return new JacksonJsonMessageConverter();
    }
}
