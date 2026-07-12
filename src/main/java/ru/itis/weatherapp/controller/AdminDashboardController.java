package ru.itis.weatherapp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.itis.weatherapp.controller.dto.NewCityPayload;
import ru.itis.weatherapp.repository.CityRepository;
import ru.itis.weatherapp.service.AdminActionService;
import ru.itis.weatherapp.service.CityAlreadyExistsException;
import ru.itis.weatherapp.service.CityService;
import ru.itis.weatherapp.service.UserService;

import java.util.UUID;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final UserService userService;
    private final AdminActionService adminActionService;
    private final CityService cityService;


    @GetMapping("/city/create")
    public String createCityForm(Model model) {
        model.addAttribute("cityPayload", new NewCityPayload("", "", null, null));
        return "admin/create_city";
    }

    @PostMapping("/city/create")
    public String createCity(@Valid @ModelAttribute("cityPayload") NewCityPayload cityPayload,
                             BindingResult bindingResult) throws CityAlreadyExistsException {

        if (bindingResult.hasErrors()) {
            return "admin/create_city";
        }
        cityService.createCity(cityPayload);

        return "redirect:/admin/city/create?success";
    }

    @GetMapping("/dashboard")
    public String getDashboard(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("cities", cityService.findAllCurrentCities());
        return "admin/dashboard";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable UUID id, @RequestParam boolean enabled) {
        userService.toggleUserStatus(id, enabled);
        return "redirect:/admin/dashboard?userUpdated";
    }

    @PostMapping("/users/{id}/reset-password")
    public String resetUserPassword(@PathVariable UUID id) {
        userService.resetUserPasswordByAdmin(id);
        return "redirect:/admin/dashboard?passwordReset";
    }

    @PostMapping("/cities/{id}/toggle")
    public String toggleCity(@PathVariable UUID id, @RequestParam boolean enabled) {
        adminActionService.toggleCityStatus(id, enabled);
        return "redirect:/admin/dashboard?cityUpdated";
    }

    @PostMapping("/cities/{id}/delete")
    public String deleteCity(@PathVariable UUID id) {
        adminActionService.deleteCity(id);
        return "redirect:/admin/dashboard?cityDeleted";
    }

    @PostMapping("/actions/clear-cache")
    public String clearCache() {
        adminActionService.clearAllWeatherCaches();
        return "redirect:/admin/dashboard?cacheCleared";
    }

    @PostMapping("/actions/force-update")
    public String forceUpdate() {
        adminActionService.forceUpdateAllActiveCities();
        return "redirect:/admin/dashboard?updateStarted";
    }
}