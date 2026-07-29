package com.weatheradvisor.agent.service;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class FarmerAdvisoryService {

    public List<String> getAdvice(
            double temperature,
            int humidity,
            double windSpeed,
            String description) {

        List<String> advice = new ArrayList<>();

        if (temperature > 35) {
            advice.add("🌡 High temperature detected. Increase irrigation frequency.");
        }

        if (humidity > 80) {
            advice.add("💧 High humidity may cause fungal diseases.");
        }

        if (windSpeed > 20) {
            advice.add("💨 Avoid pesticide spraying due to strong winds.");
        }

        if (description.toLowerCase().contains("rain")) {
            advice.add("🌧 Rain expected. Delay irrigation and fertilizer application.");
        }

        if (advice.isEmpty()) {
            advice.add("✅ Weather conditions are suitable for farming.");
        }

        return advice;
    }
}