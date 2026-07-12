package ru.itis.weatherapp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.itis.weatherapp.service.CityService;
import ru.itis.weatherapp.service.UserService;

import java.security.Principal;
import java.util.UUID;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserService userService;
    private final CityService cityService;

    @GetMapping
    public String viewProfile(Principal principal, Model model) {
        model.addAttribute("myCities", userService.getUserCities(principal.getName()));
        model.addAttribute("allCities", cityService.getActiveCitiesForSearch());
        model.addAttribute("Role", userService.getRoleByUsername(principal.getName()));
        return "profile/view";
    }

    @PostMapping("/cities/add")
    public String addCityToProfile(@RequestParam UUID cityId, Principal principal) {
        userService.addCityToProfile(principal.getName(), cityId);
        return "redirect:/profile";
    }

    @PostMapping("/cities/remove")
    public String removeCityFromProfile(@RequestParam UUID cityId, Principal principal) {
        userService.removeCityFromProfile(principal.getName(), cityId);
        return "redirect:/profile";
    }

    @PostMapping("/password/request")
    public String requestPasswordChange(Principal principal) {
        userService.initiatePasswordChange(principal.getName());
        return "redirect:/profile/password/confirm";
    }

    @GetMapping("/password/confirm")
    public String confirmPasswordPage() {
        return "profile/confirm_password";
    }

    @PostMapping("/password/confirm")
    public String processPasswordChange(@RequestParam String code,
                                        @RequestParam String newPassword,
                                        Principal principal,
                                        Model model) {
        try {
            userService.confirmPasswordChange(principal.getName(), code, newPassword);
            return "redirect:/profile?passwordChanged";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "profile/confirm_password";
        }
    }
}