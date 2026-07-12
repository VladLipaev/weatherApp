package ru.itis.weatherapp.console;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.itis.weatherapp.config.RabbitMQConfig;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.entity.User;
import ru.itis.weatherapp.repository.CityRepository;
import ru.itis.weatherapp.repository.UserRepository;
import ru.itis.weatherapp.service.AdminActionService;
import ru.itis.weatherapp.service.CityAlreadyExistsException;
import ru.itis.weatherapp.service.CityService;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeatherConsoleCommandsTest {

    @Mock
    private CityService cityService;
    @Mock
    private CityRepository cityRepository;
    @Mock
    private AdminActionService adminActionService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private WeatherConsoleCommands consoleCommands;

    @Test
    @DisplayName("Консоль: Успешное добавление города возвращает сообщение об успехе")
    void addCity_Success() throws Exception, CityAlreadyExistsException {
        // Given
        when(cityService.createCity(any())).thenReturn(new City());

        // When
        String result = consoleCommands.addCity("Казань", "Россия", new BigDecimal("55.79"), new BigDecimal("49.11"));

        // Then
        assertTrue(result.contains("успешно добавлен"));
        verify(cityService, times(1)).createCity(any());
    }

    @Test
    @DisplayName("Консоль: Ошибка добавления города возвращает сообщение с текстом ошибки")
    void addCity_Error() throws Exception, CityAlreadyExistsException {
        // Given
        when(cityService.createCity(any())).thenThrow(new RuntimeException("БД недоступна"));

        // When
        String result = consoleCommands.addCity("Казань", "Россия", new BigDecimal("55.79"), new BigDecimal("49.11"));

        // Then
        assertTrue(result.contains("Ошибка добавления"));
        assertTrue(result.contains("БД недоступна"));
    }

    @Test
    @DisplayName("Консоль: Обновление погоды без параметров запускает массовый апдейт")
    void updateWeather_AllCities() {
        // When
        String result = consoleCommands.updateWeather(null);

        // Then
        assertTrue(result.contains("ВСЕХ активных городов"));
        verify(adminActionService, times(1)).forceUpdateAllActiveCities();
    }

    @Test
    @DisplayName("Консоль: Обновление погоды по конкретному UUID отправляет таску в RabbitMQ")
    void updateWeather_SingleCity_Success() {
        // Given
        UUID cityId = UUID.randomUUID();
        City city = new City();
        city.setId(cityId);
        city.setCity("Москва");

        when(cityRepository.findById(cityId)).thenReturn(Optional.of(city));

        // When
        String result = consoleCommands.updateWeather(cityId.toString());

        // Then
        assertTrue(result.contains("Москва"));
        verify(rabbitTemplate, times(1)).convertAndSend(eq(""), eq(RabbitMQConfig.WEATHER_UPDATE_QUEUE), any(Object.class));
    }

    @Test
    @DisplayName("Консоль: Успешное создание учетной записи администратора")
    void createAdmin_Success() {
        // Given
        when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret")).thenReturn("hashed_secret");
        when(userRepository.save(any(User.class))).thenReturn(new User());

        // When
        String result = consoleCommands.createAdmin("admin", "admin@app.com", "secret");

        // Then
        assertTrue(result.contains("успешно создан"));
        verify(userRepository, times(1)).save(any(User.class));
    }
}