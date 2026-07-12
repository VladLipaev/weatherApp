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
import ru.itis.weatherapp.service.CityService;
import ru.itis.weatherapp.service.UserService;

import java.security.Principal;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileControllerTest {

    @Mock
    private UserService userService;
    @Mock
    private CityService cityService;
    @Mock
    private Principal principal;

    @InjectMocks
    private UserProfileController userProfileController;

    private Model model;
    private final String username = "testUser";

    @BeforeEach
    void setUp() {
        model = new ExtendedModelMap();
        lenient().when(principal.getName()).thenReturn(username);
    }

    @Test
    @DisplayName("Профиль: Отображение страницы личного кабинета со списками городов и ролью")
    void viewProfile_ReturnsCorrectViewAndModel() {
        // Given
        when(userService.getUserCities(username)).thenReturn(Collections.emptyList());
        when(cityService.getActiveCitiesForSearch()).thenReturn(Collections.emptyList());
        when(userService.getRoleByUsername(username)).thenReturn("USER");

        // When
        String viewName = userProfileController.viewProfile(principal, model);

        // Then
        assertEquals("profile/view", viewName);
        assertEquals(Collections.emptyList(), model.getAttribute("myCities"));
        assertEquals(Collections.emptyList(), model.getAttribute("allCities"));
        assertEquals("USER", model.getAttribute("Role"));
    }

    @Test
    @DisplayName("Профиль: Успешное добавление города в профиль делает редирект")
    void addCityToProfile_RedirectsToProfile() {
        // Given
        UUID cityId = UUID.randomUUID();
        doNothing().when(userService).addCityToProfile(username, cityId);

        // When
        String viewName = userProfileController.addCityToProfile(cityId, principal);

        // Then
        assertEquals("redirect:/profile", viewName);
        verify(userService, times(1)).addCityToProfile(username, cityId);
    }

    @Test
    @DisplayName("Профиль: Успешное удаление города из профиля делает редирект")
    void removeCityFromProfile_RedirectsToProfile() {
        // Given
        UUID cityId = UUID.randomUUID();
        doNothing().when(userService).removeCityFromProfile(username, cityId);

        // When
        String viewName = userProfileController.removeCityFromProfile(cityId, principal);

        // Then
        assertEquals("redirect:/profile", viewName);
        verify(userService, times(1)).removeCityFromProfile(username, cityId);
    }

    @Test
    @DisplayName("Профиль: Запрос на смену пароля инициирует отправку OTP-кода")
    void requestPasswordChange_RedirectsToConfirm() {
        // Given
        doNothing().when(userService).initiatePasswordChange(username);

        // When
        String viewName = userProfileController.requestPasswordChange(principal);

        // Then
        assertEquals("redirect:/profile/password/confirm", viewName);
        verify(userService, times(1)).initiatePasswordChange(username);
    }

    @Test
    @DisplayName("Профиль: Отображение страницы ввода кода подтверждения пароля")
    void confirmPasswordPage_ReturnsCorrectView() {
        // When
        String viewName = userProfileController.confirmPasswordPage();

        // Then
        assertEquals("profile/confirm_password", viewName);
    }

    @Test
    @DisplayName("Профиль: Успешный ввод кода подтверждения меняет пароль")
    void processPasswordChange_Success() {
        // Given
        String code = "123456";
        String newPassword = "newPassword123";
        doNothing().when(userService).confirmPasswordChange(username, code, newPassword);

        // When
        String viewName = userProfileController.processPasswordChange(code, newPassword, principal, model);

        // Then
        assertEquals("redirect:/profile?passwordChanged", viewName);
        verify(userService, times(1)).confirmPasswordChange(username, code, newPassword);
    }

    @Test
    @DisplayName("Профиль: Ошибка валидации кода возвращает на форму подтверждения с текстом ошибки")
    void processPasswordChange_WithException() {
        // Given
        String code = "000000";
        String newPassword = "newPassword123";
        doThrow(new IllegalArgumentException("Неверный код"))
                .when(userService).confirmPasswordChange(username, code, newPassword);

        // When
        String viewName = userProfileController.processPasswordChange(code, newPassword, principal, model);

        // Then
        assertEquals("profile/confirm_password", viewName);
        assertEquals("Неверный код", model.getAttribute("error"));
    }
}