package com.example.weatherapi.controller;

import com.example.weatherapi.service.WeatherService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {
    private final WeatherService service;

    public WeatherController(WeatherService service) {
        this.service = service;
    }

    @GetMapping("/{city}")
    public String getWeather(@PathVariable String city) {
        try {
            return service.getWeather(city);
        } catch (Exception e) {
            e.printStackTrace(); // 👈 print the real cause
            return "{ \"error\": \"" + e.getMessage() + "\" }";
        }
    }
}
