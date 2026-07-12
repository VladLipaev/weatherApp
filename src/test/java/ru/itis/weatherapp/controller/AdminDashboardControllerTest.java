package ru.itis.weatherapp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import ru.itis.weatherapp.controller.dto.NewCityPayload;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.service.AdminActionService;
import ru.itis.weatherapp.service.CityAlreadyExistsException;
import ru.itis.weatherapp.service.CityService;
import ru.itis.weatherapp.service.UserService;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminDashboardControllerTest {

    @Mock
    private UserService userService;
    @Mock
    private AdminActionService adminActionService;
    @Mock
    private CityService cityService;

    @InjectMocks
    private AdminDashboardController adminDashboardController;

    private Model model;

    @BeforeEach
    void setUp() {
        model = new ExtendedModelMap();
    }

    @Test
    @DisplayName("Админка: Отображение формы создания города")
    void createCityForm_ReturnsCorrectView() {
        String viewName = adminDashboardController.createCityForm(model);
        assertEquals("admin/create_city", viewName);
        verifyNoInteractions(cityService);
    }

    @Test
    @DisplayName("Админка: Ошибка валидации формы создания города")
    void createCity_WithValidationErrors() throws CityAlreadyExistsException {
        NewCityPayload payload = new NewCityPayload("", "", null, null);
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(true);

        String viewName = adminDashboardController.createCity(payload, bindingResult);

        assertEquals("admin/create_city", viewName);
        verify(cityService, never()).createCity(any());
    }

    @Test
    @DisplayName("Админка: Успешное создание города через форму")
    void createCity_Success() throws CityAlreadyExistsException {
        NewCityPayload payload = new NewCityPayload("Казань", "Россия", new BigDecimal("55.79"), new BigDecimal("49.11"));
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(false);
        when(cityService.createCity(payload)).thenReturn(new City());

        String viewName = adminDashboardController.createCity(payload, bindingResult);

        assertEquals("redirect:/admin/city/create?success", viewName);
        verify(cityService, times(1)).createCity(payload);
    }

    @Test
    @DisplayName("Админка: Отображение главного дашборда")
    void getDashboard_ReturnsCorrectView() {
        when(userService.getAllUsers()).thenReturn(Collections.emptyList());
        when(cityService.findAllCurrentCities()).thenReturn(Collections.emptyList());

        String viewName = adminDashboardController.getDashboard(model);

        assertEquals("admin/dashboard", viewName);
        verify(userService, times(1)).getAllUsers();
        verify(cityService, times(1)).findAllCurrentCities();
    }

    @Test
    @DisplayName("Админка: Переключение статуса бана/активации пользователя")
    void toggleUser_RedirectsToDashboard() {
        UUID userId = UUID.randomUUID();
        doNothing().when(userService).toggleUserStatus(userId, false);

        String viewName = adminDashboardController.toggleUser(userId, false);

        assertEquals("redirect:/admin/dashboard?userUpdated", viewName);
        verify(userService, times(1)).toggleUserStatus(userId, false);
    }

    @Test
    @DisplayName("Админка: Сброс пароля пользователя")
    void resetUserPassword_RedirectsToDashboard() {
        UUID userId = UUID.randomUUID();
        doNothing().when(userService).resetUserPasswordByAdmin(userId);

        String viewName = adminDashboardController.resetUserPassword(userId);

        assertEquals("redirect:/admin/dashboard?passwordReset", viewName);
        verify(userService, times(1)).resetUserPasswordByAdmin(userId);
    }

    @Test
    @DisplayName("Админка: Переключение статуса активности города")
    void toggleCity_RedirectsToDashboard() {
        UUID cityId = UUID.randomUUID();
        doNothing().when(adminActionService).toggleCityStatus(cityId, true);

        String viewName = adminDashboardController.toggleCity(cityId, true);

        assertEquals("redirect:/admin/dashboard?cityUpdated", viewName);
        verify(adminActionService, times(1)).toggleCityStatus(cityId, true);
    }

    @Test
    @DisplayName("Админка: Полное удаление города")
    void deleteCity_RedirectsToDashboard() {
        UUID cityId = UUID.randomUUID();
        doNothing().when(adminActionService).deleteCity(cityId);

        String viewName = adminDashboardController.deleteCity(cityId);

        assertEquals("redirect:/admin/dashboard?cityDeleted", viewName);
        verify(adminActionService, times(1)).deleteCity(cityId);
    }

    @Test
    @DisplayName("Админка: Очистка кэша через кнопку")
    void clearCache_RedirectsToDashboard() {
        doNothing().when(adminActionService).clearAllWeatherCaches();

        String viewName = adminDashboardController.clearCache();

        assertEquals("redirect:/admin/dashboard?cacheCleared", viewName);
        verify(adminActionService, times(1)).clearAllWeatherCaches();
    }

    @Test
    @DisplayName("Админка: Принудительный форс-апдейт погоды по RabbitMQ")
    void forceUpdate_RedirectsToDashboard() {
        doNothing().when(adminActionService).forceUpdateAllActiveCities();

        String viewName = adminDashboardController.forceUpdate();

        assertEquals("redirect:/admin/dashboard?updateStarted", viewName);
        verify(adminActionService, times(1)).forceUpdateAllActiveCities();
    }
}