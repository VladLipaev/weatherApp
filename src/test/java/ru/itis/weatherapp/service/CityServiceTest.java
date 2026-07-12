package ru.itis.weatherapp.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import ru.itis.weatherapp.controller.dto.NewCityPayload;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.repository.CityRepository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CityServiceTest {

    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private CityService cityService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Test
    @DisplayName("Ошибка получения погоды, если город с таким ID отсутствует в базе данных")
    void getCityCurrentWeatherById_ThrowsException_WhenCityNotFound() {
        // Given
        UUID targetId = UUID.randomUUID();
        when(cityRepository.findById(targetId)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                cityService.getCityCurrentWeatherById(targetId)
        );

        assertEquals("Город не найден", exception.getMessage());
        verify(cityRepository, times(1)).findById(targetId);
    }

    @Test
    @DisplayName("Успешное создание абсолютно нового города")
    void createCity_Success_NewCity() throws CityAlreadyExistsException {
        // Given
        NewCityPayload payload = new NewCityPayload("Казань", "Россия", new BigDecimal("55.79"), new BigDecimal("49.11"));
        City mockCity = new City();
        mockCity.setId(UUID.randomUUID());
        mockCity.setLatitude( new BigDecimal("55.79"));
        mockCity.setLongitude(new BigDecimal("49.11"));

        when(cityRepository.trySave(any(), eq("Казань"), eq("Россия"), eq(new BigDecimal("55.79")), eq(new BigDecimal("49.11")), eq(true)))
                .thenReturn(1); // 1 означает успешный insert
        when(cityRepository.findById(any(UUID.class))).thenReturn(Optional.of(mockCity));

        // When
        City result = cityService.createCity(payload);

        // Then
        assertNotNull(result);
        verify(cityRepository, never()).save(any());
    }

    @Test
    @DisplayName("Город уже существовал, но был выключен -> должен просто включиться обратно")
    void createCity_EnableExisting_WhenCityDisabled() throws CityAlreadyExistsException {
        // Given
        NewCityPayload payload = new NewCityPayload("Казань", "Россия", new BigDecimal("55.79"), new BigDecimal("49.11"));
        City existingDisabledCity = new City();
        existingDisabledCity.setEnabled(false);

        when(cityRepository.trySave(any(), any(), any(), any(), any(), anyBoolean())).thenReturn(0); // Конфликт
        when(cityRepository.findByLatitudeAndLongitude(new BigDecimal("55.79"), new BigDecimal("49.11"))).thenReturn(Optional.of(existingDisabledCity));
        when(cityRepository.save(any(City.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        City result = cityService.createCity(payload);

        // Then
        assertTrue(result.isEnabled());
        verify(cityRepository, times(1)).save(existingDisabledCity);
    }

    @Test
    @DisplayName("Ошибка создания города, если он уже существует и активен")
    void createCity_ThrowsException_WhenCityAlreadyActive() {
        // Given
        NewCityPayload payload = new NewCityPayload("Казань", "Россия", new BigDecimal("55.79"), new BigDecimal("49.11"));
        City existingActiveCity = new City();
        existingActiveCity.setEnabled(true);

        when(cityRepository.trySave(any(), any(), any(), any(), any(), anyBoolean())).thenReturn(0);
        when(cityRepository.findByLatitudeAndLongitude(new BigDecimal("55.79"), new BigDecimal("49.11"))).thenReturn(Optional.of(existingActiveCity));

        // When & Then
        assertThrows(CityAlreadyExistsException.class, () -> cityService.createCity(payload));
    }
}