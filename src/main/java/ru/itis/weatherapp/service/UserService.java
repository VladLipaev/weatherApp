package ru.itis.weatherapp.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.entity.User;
import ru.itis.weatherapp.entity.VerificationCode;
import ru.itis.weatherapp.repository.CityRepository;
import ru.itis.weatherapp.repository.UserRepository;
import ru.itis.weatherapp.repository.VerificationCodeRepository;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final CityRepository cityRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate stringRedisTemplate;
    private final CityService cityService;
    private final VerificationCodeRepository verificationCodeRepository;

    @Transactional(readOnly = true)
    @Cacheable(value = "user_city", key = "'user_cities_' + #username")
    public List<CityCurrentPayload> getUserCities(String username){
        List<UUID> ids = userRepository.findUserCitiesEnabledIdsByUsername(username);
        return ids.stream()
                .map(cityService::getCityCurrentWeatherById)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "user_city", key = "'user_cities_' + #username")
    public void addCityToProfile(String username, UUID cityId) {
        User user = userRepository.findByUsername(username).orElseThrow();
        City city = cityRepository.findById(cityId).orElseThrow();

        if (!user.getCities().contains(city)) {
            user.getCities().add(city);
            userRepository.save(user);
        }
    }

    @Transactional
    @CacheEvict(value = "user_city", key = "'user_cities_' + #username")
    public void removeCityFromProfile(String username, UUID cityId) {
        User user = userRepository.findByUsername(username).orElseThrow();
        user.getCities().removeIf(city -> city.getId().equals(cityId));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public void initiatePasswordChange(String username) {

        User user = userRepository.findByUsername(username).orElseThrow();

        String code = String.format("%06d", new Random().nextInt(999999));
        stringRedisTemplate.opsForValue().set("pwd_code:" + username, code, Duration.ofMinutes(10));

        emailService.sendPasswordResetCode(user.getEmail(), code);
        log.info("Код по смене пароля отправлен на адрес: {}", user.getEmail());
    }

    @Transactional
    public void confirmPasswordChange(String username, String code, String newPassword) {
        String redisKey = "pwd_code:" + username;
        String savedCode = stringRedisTemplate.opsForValue().get(redisKey);

        if (savedCode == null || !savedCode.equals(code)) {
            throw new IllegalArgumentException("Неверный или просроченный код");
        }

        User user = userRepository.findByUsername(username).orElseThrow();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        stringRedisTemplate.delete(redisKey);
        log.info("Пользователь {} сменил пароль", user.getUsername());
    }



    @Transactional
    public void registerUser(String username, String email, String password) {
        log.debug("Обработка запроса на пред-регистрацию пользователя {}", username);

        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Пользователь с таким именем уже существует");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(ru.itis.weatherapp.entity.Role.USER);
        user.setEnabled(false);

        User savedUser = userRepository.save(user);

        String code = String.format("%06d", new Random().nextInt(999999));

        VerificationCode verificationCode = new VerificationCode(code, savedUser, 15);
        verificationCodeRepository.save(verificationCode);

        emailService.sendRegistrationActivationCode(email, code);
        log.info("Пользователь {} сохранен (enabled=false), код отправлен на {}", username, email);
    }

    @Transactional
    public void confirmRegistration(String code) {
        VerificationCode verificationCode = verificationCodeRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Неверный код подтверждения"));

        if (verificationCode.isExpired()) {
            User user = verificationCode.getUser();
            verificationCodeRepository.delete(verificationCode);
            userRepository.delete(user);
            throw new IllegalArgumentException("Срок действия кода истек. Зарегистрируйтесь заново.");
        }

        User user = verificationCode.getUser();
        user.setEnabled(true);
        userRepository.save(user);
        verificationCodeRepository.delete(verificationCode);

        log.info("Пользователь {} успешно подтвердил email и активирован", user.getUsername());
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void toggleUserStatus(UUID userId, boolean enabled) {
        User user = userRepository.findById(userId).orElseThrow();
        if (user.getRole() == ru.itis.weatherapp.entity.Role.ADMIN && !enabled) {
            throw new IllegalArgumentException("Нельзя заблокировать администратора");
        }
        user.setEnabled(enabled);
        userRepository.save(user);
        if (enabled){
            log.info("Администратор разблокировал пользователя {}", user.getUsername());
        }
        else{
            log.info("Администратор заблокировал пользователя {}", user.getUsername());
        }
    }

    @Transactional
    public void resetUserPasswordByAdmin(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow();
        String newPassword = UUID.randomUUID().toString().substring(0, 8);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        emailService.sendNewPassword(user.getEmail(), newPassword);
        log.info("Админ сбросил пароль пользователю {}", user.getUsername());
    }

    @Transactional(readOnly = true)
    public String getRoleByUsername(String username){
        return userRepository.getRoleByUsername(username).toString();
    }
}