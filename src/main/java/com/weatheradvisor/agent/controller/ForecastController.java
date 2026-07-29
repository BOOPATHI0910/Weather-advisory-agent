package com.weatheradvisor.agent.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.weatheradvisor.agent.service.ForecastService;

@RestController
@RequestMapping("/forecast")
public class ForecastController {

    @Autowired
    private ForecastService forecastService;

    @GetMapping("/{city}")
    public String getForecast(@PathVariable String city) {
        return forecastService.getForecast(city);
    }
}