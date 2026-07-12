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
import ru.itis.weatherapp.service.UserService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    private Model model;

    @BeforeEach
    void setUp() {
        model = new ExtendedModelMap();
    }

    @Test
    @DisplayName("Отображение страницы подтверждения регистрации")
    void confirmRegisterPage_ReturnsCorrectView() {
        // When
        String viewName = authController.confirmRegisterPage();

        // Then
        assertEquals("auth/confirm_register", viewName);
    }

    @Test
    @DisplayName("Успешная обработка подтверждения кода регистрации")
    void processConfirmRegistration_Success() {
        // Given
        String validCode = "123456";
        doNothing().when(userService).confirmRegistration(validCode);

        // When
        String viewName = authController.processConfirmRegistration(validCode, model);

        // Then
        assertEquals("redirect:/login?registered", viewName);
        verify(userService, times(1)).confirmRegistration(validCode);
    }

    @Test
    @DisplayName("Обработка ошибки подтверждения регистрации возвращает ту же страницу с ошибкой")
    void processConfirmRegistration_Error() {
        // Given
        String invalidCode = "000000";
        doThrow(new IllegalArgumentException("Неверный код")).when(userService).confirmRegistration(invalidCode);

        // When
        String viewName = authController.processConfirmRegistration(invalidCode, model);

        // Then
        assertEquals("auth/confirm_register", viewName);
        assertEquals("Неверный код", model.getAttribute("error"));
    }
}