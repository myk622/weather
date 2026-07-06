package com.api.weather.controllers;

import com.api.weather.service.AddCityResult;
import com.api.weather.service.CityService;
import com.api.weather.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MainController {

    @Autowired
    private CityService cityService;

    @Autowired
    private WeatherService weatherService;

    @GetMapping("/")
    public String mainPage(Model model) {
        var cities = cityService.findAll().stream()
                .map(weatherService::fetchWeather)
                .toList();
        model.addAttribute("cities", cities);
        return "main";
    }

    @GetMapping("/add_city")
    public String addingPage() {
        return "add_city";
    }

    @PostMapping("/add_city")
    public String addCity(@RequestParam String title, RedirectAttributes redirectAttributes) {
        switch (cityService.addCity(title)) {
            case AddCityResult.Success success ->
                    redirectAttributes.addFlashAttribute("successMessage", "Successfully added " + success.city().getTitle() + "!");
            case AddCityResult.Duplicate ignored ->
                    redirectAttributes.addFlashAttribute("errorMessage", "That city is already on your list.");
            case AddCityResult.CityNotFound ignored ->
                    redirectAttributes.addFlashAttribute("errorMessage", "This city does not exist!");
            case AddCityResult.InvalidInput ignored ->
                    redirectAttributes.addFlashAttribute("errorMessage", "Please enter a city name.");
        }
        return "redirect:/";
    }

    @GetMapping("/remove/{id}")
    public String removeCity(@PathVariable long id, RedirectAttributes redirectAttributes) {
        boolean removed = cityService.removeCity(id);
        if (removed) {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully removed!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "That city no longer exists.");
        }
        return "redirect:/";
    }
}
