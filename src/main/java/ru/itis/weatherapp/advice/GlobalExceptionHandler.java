package ru.itis.weatherapp.advice;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import ru.itis.weatherapp.listener.WeatherApiException;
import ru.itis.weatherapp.service.CityAlreadyExistsException;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(CityAlreadyExistsException.class)
    public String handleCityAlreadyExists(CityAlreadyExistsException ex, RedirectAttributes redirectAttributes) {
        log.warn("Попытка создать дубликат города: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/admin/city/create";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        log.warn("Ошибка бизнес-логики: {}", ex.getMessage());
        String referer = request.getHeader("Referer");
        redirectAttributes.addFlashAttribute("error", ex.getMessage());

        return "redirect:" + (referer != null ? referer : "/");
    }
    @ExceptionHandler(WeatherApiException.class)
    public String handleWeatherApiError(WeatherApiException ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        log.error("Сбой интеграции с погодным API: {}", ex.getMessage(), ex);

        String referer = request.getHeader("Referer");
        redirectAttributes.addFlashAttribute("error", "Проблема с внешним сервисом погоды. Мы уже разбираемся.");

        return "redirect:" + (referer != null ? referer : "/");
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleAllOtherExceptions(Exception ex, HttpServletRequest request) {
        log.error("Критическая ошибка при запросе {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("errorTitle", "Упс! Что-то пошло не так");
        mav.addObject("errorMessage", "Произошла непредвиденная ошибка на сервере. Наши инженеры уже уведомлены.");
        return mav;
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleNoResourceFound(Exception ex, HttpServletRequest request){
        log.error("Ошибка запроса {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        return new ModelAndView("error/404");
    }
}