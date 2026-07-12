package ru.itis.weatherapp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.itis.weatherapp.service.CityCurrentPayload;
import ru.itis.weatherapp.service.CitySearchPayload;
import ru.itis.weatherapp.service.CityService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/public/cities")
@RequiredArgsConstructor
public class PublicApiController {

    private final CityService cityService;

    @GetMapping("/search")
    public List<CitySearchPayload> getSearchList() {
        return cityService.getActiveCitiesForSearch();
    }

    @GetMapping("/{id}/current")
    public CityCurrentPayload getCityWeather(@PathVariable UUID id) {
        return cityService.getCityCurrentWeatherById(id);
    }
}