package ru.itis.weatherapp.console;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.itis.weatherapp.client.UpdateWeatherMessage;
import ru.itis.weatherapp.config.RabbitMQConfig;
import ru.itis.weatherapp.controller.dto.NewCityPayload;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.entity.Role;
import ru.itis.weatherapp.entity.User;
import ru.itis.weatherapp.repository.CityRepository;
import ru.itis.weatherapp.repository.UserRepository;
import ru.itis.weatherapp.service.AdminActionService;
import ru.itis.weatherapp.service.CityAlreadyExistsException;
import ru.itis.weatherapp.service.CityService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@ShellComponent
@RequiredArgsConstructor
@Slf4j
public class WeatherConsoleCommands {

    private final CityService cityService;
    private final CityRepository cityRepository;
    private final AdminActionService adminActionService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RabbitTemplate rabbitTemplate;

    // 1. Добавление города (по имени, стране, широте и долготе)
    // Пример: add-city --name Казань --country Россия --lat 55.79 --lon 49.11
    @ShellMethod(key = "add-city", value = "Добавить новый город в систему")
    public String addCity(@ShellOption(value = "name") String name,
                          @ShellOption(value = "country") String country,
                          @ShellOption(value = "lat") BigDecimal lat,
                          @ShellOption(value = "lon") BigDecimal lon) {
        try {
            NewCityPayload payload = new NewCityPayload(name, country, lat, lon);
            cityService.createCity(payload);
            return "Город " + name + " успешно добавлен!";
        } catch (Exception e) {
            return "Ошибка добавления: " + e.getMessage();
        } catch (CityAlreadyExistsException e) {
            throw new RuntimeException(e);
        }
    }

    // 2. Обновление погоды по всем активным городам и по конкретному городу
    // Пример 1: update-weather
    // Пример 2: update-weather --cityId <UUID>
    @ShellMethod(key = "update-weather", value = "Обновить погоду для всех городов или для конкретного по ID")
    public String updateWeather(@ShellOption(value = "cityId", defaultValue = ShellOption.NULL) String cityIdStr) {
        if (cityIdStr == null) {
            adminActionService.forceUpdateAllActiveCities();
            return "Задачи на обновление ВСЕХ активных городов отправлены в RabbitMQ!";
        } else {
            try {
                UUID cityId = UUID.fromString(cityIdStr);
                City city = cityRepository.findById(cityId)
                        .orElseThrow(() -> new IllegalArgumentException("Город с таким ID не найден"));

                UpdateWeatherMessage message = new UpdateWeatherMessage(city.getId(), city.getLatitude(), city.getLongitude());
                rabbitTemplate.convertAndSend("", RabbitMQConfig.WEATHER_UPDATE_QUEUE, message);
                return "задача на обновление города [" + city.getCity() + "] отправлена в RabbitMQ!";
            } catch (Exception e) {
                return "Ошибка: " + e.getMessage();
            }
        }
    }

    // 3. Создание учётки администратора
    // Пример: create-admin --username root --email admin@app.com --password secret
    @ShellMethod(key = "create-admin", value = "Создать учетную запись администратора")
    public String createAdmin(@ShellOption(value = "username") String username,
                              @ShellOption(value = "email") String email,
                              @ShellOption(value = "password") String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            return "Пользователь с таким логином уже существует!";
        }

        User admin = new User();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);

        userRepository.save(admin);
        log.info("Консоль: Создан админ {}", username);
        return "Админ [" + username + "] успешно создан и активирован!";
    }
}