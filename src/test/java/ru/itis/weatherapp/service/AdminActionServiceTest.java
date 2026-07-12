package ru.itis.weatherapp.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import ru.itis.weatherapp.config.RabbitMQConfig;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.repository.CityRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminActionServiceTest {

    @Mock
    private CityRepository cityRepository;
    @Mock
    private CacheManager cacheManager;
    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private AdminActionService adminActionService;

    @Test
    @DisplayName("Успешная очистка всех кэшей погоды и пользователей")
    void clearAllWeatherCaches_Success() {
        // Given
        Cache mockWeatherCache = mock(Cache.class);
        Cache mockUserCache = mock(Cache.class);
        when(cacheManager.getCache("weather")).thenReturn(mockWeatherCache);
        when(cacheManager.getCache("user_city")).thenReturn(mockUserCache);

        // When
        adminActionService.clearAllWeatherCaches();

        // Then
        verify(mockWeatherCache, times(1)).clear();
        verify(mockUserCache, times(1)).clear();
    }

    @Test
    @DisplayName("Принудительное обновление отправляет сообщения во все активные города")
    void forceUpdateAllActiveCities_Success() {
        // Given
        City city1 = new City();
        city1.setId(UUID.randomUUID());
        city1.setLatitude(new BigDecimal("55.0"));
        city1.setLongitude(new BigDecimal("45.0"));

        City city2 = new City();
        city2.setId(UUID.randomUUID());
        city2.setLatitude(new BigDecimal("56.0"));
        city2.setLongitude(new BigDecimal("46.0"));

        when(cityRepository.findAllByEnabledTrue()).thenReturn(List.of(city1, city2));

        // When
        adminActionService.forceUpdateAllActiveCities();

        // Then
        verify(rabbitTemplate, times(2)).convertAndSend(eq(""), eq(RabbitMQConfig.WEATHER_UPDATE_QUEUE), any(Object.class));
    }

    @Test
    @DisplayName("Корректный возврат количества сообщений в очереди RabbitMQ")
    void getQueueMessageCount_Success() {
        // Given
        when(rabbitTemplate.execute(any())).thenReturn(15);

        // When
        Integer count = adminActionService.getQueueMessageCount();

        // Then
        assertEquals(15, count);
    }
}