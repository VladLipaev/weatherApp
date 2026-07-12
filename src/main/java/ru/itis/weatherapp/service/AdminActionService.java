package ru.itis.weatherapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itis.weatherapp.client.UpdateWeatherMessage;
import ru.itis.weatherapp.config.RabbitMQConfig;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.repository.CityRepository;
import ru.itis.weatherapp.repository.UserRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminActionService {

    private final CityRepository cityRepository;
    private final CacheManager cacheManager;
    private final RabbitTemplate rabbitTemplate;
    private final UserRepository userRepository;

    public void clearAllWeatherCaches() {
        Cache weatherCache = cacheManager.getCache("weather");
        Cache userCache = cacheManager.getCache("user_city");
        Cache citiesCache = cacheManager.getCache("cities");
        if (weatherCache != null) {
            weatherCache.clear();
        }
        if (userCache != null) {
            userCache.clear();
        }
        if (citiesCache != null){
            citiesCache.clear();
        }
    }

    public void forceUpdateAllActiveCities() {
        List<City> activeCities = cityRepository.findAllByEnabledTrue();
        for (City city : activeCities) {
            UpdateWeatherMessage message = new UpdateWeatherMessage(
                    city.getId(), city.getLatitude(), city.getLongitude()
            );
            rabbitTemplate.convertAndSend("", RabbitMQConfig.WEATHER_UPDATE_QUEUE, message);
        }
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "weather", key = "'active_cities_list'"),
            @CacheEvict(value = "weather", key = "'all_cities_current'"),
            @CacheEvict(value = "weather", key = "'city_current_' + #cityId"),
            @CacheEvict(value = "weather", key = "'city_detailed_' + #cityId"),
            @CacheEvict(value = "cities", key = "'list'")
    })
    public void toggleCityStatus(UUID cityId, boolean enabled) {
        List<String> usernames = userRepository.findUsernamesByCityId(cityId);
        System.out.println(usernames);
        Cache userCityCache = cacheManager.getCache("user_city");
        if (userCityCache != null) {
            for (String username : usernames) {
                userCityCache.evict("user_cities_" + username);
            }
        }

        City city = cityRepository.findById(cityId).orElseThrow();
        city.setEnabled(enabled);
        cityRepository.save(city);
    }



    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "weather", key = "'active_cities_list'"),
            @CacheEvict(value = "weather", key = "'all_cities_current'"),
            @CacheEvict(value = "weather", key = "'city_current_' + #cityId"),
            @CacheEvict(value = "weather", key = "'city_detailed_' + #cityId"),
            @CacheEvict(value = "cities", key = "'list'")
    })

    public void deleteCity(UUID cityId) {
        cityRepository.deleteById(cityId);
        List<String> usernames = userRepository.findUsernamesByCityId(cityId);
        Cache userCityCache = cacheManager.getCache("user_city");
        if (userCityCache != null) {
            for (String username : usernames) {
                userCityCache.evict("user_cities_" + username);
            }
        }
    }

    public Integer getQueueMessageCount() {
        try {
            return rabbitTemplate.execute(channel ->
                    (int) channel.messageCount(RabbitMQConfig.WEATHER_UPDATE_QUEUE)
            );
        } catch (Exception e) {
            return -1;
        }
    }
}