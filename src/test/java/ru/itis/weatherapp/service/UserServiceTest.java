package ru.itis.weatherapp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.entity.Role;
import ru.itis.weatherapp.entity.User;
import ru.itis.weatherapp.entity.VerificationCode;
import ru.itis.weatherapp.repository.CityRepository;
import ru.itis.weatherapp.repository.UserRepository;
import ru.itis.weatherapp.repository.VerificationCodeRepository;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private VerificationCodeRepository verificationCodeRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailService emailService;

    @Mock
    private  CityRepository cityRepository;

    @InjectMocks
    private UserService userService;

    private String username;
    private String email;
    private String rawPassword;
    private String encodedPassword;

    @BeforeEach
    void setUp() {
        username = "testuser";
        email = "test@mail.com";
        rawPassword = "password123";
        encodedPassword = "hashed_password";
    }

    @Test
    @DisplayName("Успешная инициализация регистрации (user.enabled = false)")
    void registerUser_Success() {
        // Given
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        userService.registerUser(username, email, rawPassword);

        // Then
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals(username, savedUser.getUsername());
        assertEquals(email, savedUser.getEmail());
        assertEquals(encodedPassword, savedUser.getPassword());
        assertEquals(Role.USER, savedUser.getRole());
        assertFalse(savedUser.isEnabled());

        verify(verificationCodeRepository, times(1)).save(any());
        verify(emailService, times(1)).sendRegistrationActivationCode(eq(email), anyString());
    }

    @Test
    @DisplayName("Ошибка регистрации, если имя пользователя уже существует в БД")
    void registerUser_ThrowsException_WhenUserExists() {

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(new User()));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                userService.registerUser(username, email, rawPassword)
        );

        assertEquals("Пользователь с таким именем уже существует", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
        verify(emailService, never()).sendRegistrationActivationCode(anyString(), anyString());
    }

    @Test
    @DisplayName("Ошибка подтверждения, если срок действия кода регистрации истек")
    void confirmRegistration_ThrowsException_WhenCodeExpired() {
        // Given
        String code = "123456";
        User mockUser = new User();
        VerificationCode expiredCode = new VerificationCode(code, mockUser, -5); // Просрочен на 5 минут

        when(verificationCodeRepository.findByCode(code)).thenReturn(Optional.of(expiredCode));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                userService.confirmRegistration(code)
        );

        assertTrue(exception.getMessage().contains("Срок действия кода истек"));
        verify(userRepository, times(1)).delete(mockUser);
        verify(verificationCodeRepository, times(1)).delete(expiredCode);
    }

    @Test
    @DisplayName("Успешное добавление города в профиль пользователя")
    void addCityToProfile_Success() {
        // Given
        String username = "testuser";
        UUID cityId = UUID.randomUUID();

        User user = new User();
        user.setCities(new ArrayList<>()); // Пустой список городов

        City city = new City();
        city.setId(cityId);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(cityRepository.findById(cityId)).thenReturn(Optional.of(city));

        // When
        userService.addCityToProfile(username, cityId);

        // Then
        assertEquals(1, user.getCities().size());
        assertTrue(user.getCities().contains(city));
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("Успешное удаление города из профиля пользователя")
    void removeCityFromProfile_Success() {
        // Given
        String username = "testuser";
        UUID cityId = UUID.randomUUID();

        City city = new City();
        city.setId(cityId);

        User user = new User();
        user.setCities(new ArrayList<>());
        user.getCities().add(city);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // When
        userService.removeCityFromProfile(username, cityId);

        // Then
        assertTrue(user.getCities().isEmpty());
        verify(userRepository, times(1)).save(user);
    }
}