package ru.itis.weatherapp.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.itis.weatherapp.service.CityDetailedPayload;
import ru.itis.weatherapp.service.CityService;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class CityPageController {

    private final CityService cityService;

    @GetMapping("/city/{id}")
    public String getCityPage(@PathVariable UUID id, Model model) {
        CityDetailedPayload cityData = cityService.getCityDetailedWeatherById(id);
        model.addAttribute("cityData", cityData);
        return "public/city_detail";
    }
}