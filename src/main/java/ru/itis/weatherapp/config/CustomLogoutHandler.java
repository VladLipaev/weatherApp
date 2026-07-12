package ru.itis.weatherapp.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomLogoutHandler implements LogoutHandler {

    private final CacheManager cacheManager;

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            String username = authentication.getName();

            Cache userCityCache = cacheManager.getCache("user_city");

            if (userCityCache != null) {
                String cacheKey = "user_cities_" + username;
                userCityCache.evict(cacheKey);

                log.info("Кэш [{}] успешно инвалидирован при выходе пользователя {}", cacheKey, username);
            }
        }
    }
}