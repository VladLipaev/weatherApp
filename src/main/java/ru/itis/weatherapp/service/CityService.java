package ru.itis.weatherapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itis.weatherapp.controller.dto.NewCityPayload;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.listener.CityCreatedEvent;
import ru.itis.weatherapp.listener.CityWeatherInfo;
import ru.itis.weatherapp.repository.CityRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CityService {

    private final CityRepository cityRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "weather", key = "'active_cities_list'"),
            @CacheEvict(value = "cities", key = "'list'")
    })
    public City createCity(NewCityPayload payload) throws CityAlreadyExistsException {
        UUID uuid = UUID.randomUUID();
        int insertedCnt = cityRepository.trySave(uuid, payload.city(), payload.country(), payload.latitude(), payload.longitude(), true);

        if (insertedCnt > 0) {
            City newCity = cityRepository.findById(uuid).orElseThrow();
            eventPublisher.publishEvent(new CityCreatedEvent(newCity.getId(), newCity.getLatitude(), newCity.getLongitude()));
            return newCity;
        } else {
            City existing = cityRepository.findByLatitudeAndLongitude(payload.latitude(), payload.longitude())
                    .orElseThrow(() -> new IllegalStateException("Конфликт есть, но город не найден"));

            if (!existing.isEnabled()) {
                existing.setEnabled(true);
                return cityRepository.save(existing);
            }
            throw new CityAlreadyExistsException("Город с такими координатами уже существует");
        }
    }


    @Caching(evict = {
            @CacheEvict(value = "weather", key = "'all_cities_current'"),
            @CacheEvict(value = "weather", key = "'city_current_' + #uuid"),
            @CacheEvict(value = "weather", key = "'city_detailed_' + #uuid")
    })
    @Transactional
    public void addCityWeatherInfo(UUID uuid, CityWeatherInfo weatherInfo) {
        cityRepository.updateWeatherInfo(uuid, weatherInfo, OffsetDateTime.now());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "weather", key = "'all_cities_current'")
    public List<CityCurrentPayload> getCitiesCurrentWeatherInfo() {
        List<City> cities = cityRepository.findAll();

        return cities.stream()
                .map(city -> {
                    CityWeatherInfo.CurrentWeather current = null;
                    if (city.getWeatherInfo() != null) {
                        current = city.getWeatherInfo().currentWeather();
                    }

                    return new CityCurrentPayload(
                            city.getId(),
                            city.getCity(),
                            city.getCountry(),
                            city.getLatitude(),
                            city.getLongitude(),
                            current
                    );
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "weather", key = "'active_cities_list'")
    public List<CitySearchPayload> getActiveCitiesForSearch() {
        return cityRepository.findAllByEnabledTrue().stream()
                .map(city -> new CitySearchPayload(city.getId(), city.getCity(), city.getCountry()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "weather", key = "'city_current_' + #id")
    public CityCurrentPayload getCityCurrentWeatherById(UUID id) {
        City city = cityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Город не найден"));

        CityWeatherInfo.CurrentWeather current = null;
        if (city.getWeatherInfo() != null) {
            current = city.getWeatherInfo().currentWeather();
        }

        return new CityCurrentPayload(
                city.getId(),
                city.getCity(),
                city.getCountry(),
                city.getLatitude(),
                city.getLongitude(),
                current
        );
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "weather", key = "'city_detailed_' + #id")
    public CityDetailedPayload getCityDetailedWeatherById(UUID id) {
        City city = cityRepository.findByIdAndEnabled(id, true)
                .orElseThrow(() -> new IllegalArgumentException("Город не найден"));

        return new CityDetailedPayload(
                city.getId(),
                city.getCity(),
                city.getCountry(),
                city.getWeatherInfo()
        );
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "cities", key = "'list'")
    public List<City> findAllCurrentCities() {
        return cityRepository
                .findAll();
    }
}