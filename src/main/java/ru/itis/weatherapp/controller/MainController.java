package ru.itis.weatherapp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.itis.weatherapp.service.CityCurrentPayload;
import ru.itis.weatherapp.service.UserService;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final UserService userService;

    @GetMapping("/")
    public String indexPage(Principal principal, Model model) {
        if (principal != null) {
            List<CityCurrentPayload> favoriteCitiesWeather = userService.getUserCities(principal.getName());
            model.addAttribute("favoriteCities", favoriteCitiesWeather);
        }

        return "index";
    }
}