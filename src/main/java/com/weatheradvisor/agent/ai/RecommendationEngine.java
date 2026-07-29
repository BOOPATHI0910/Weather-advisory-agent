package com.weatheradvisor.agent.ai;

import com.weatheradvisor.agent.dto.AdvisoryResponse;
import com.weatheradvisor.agent.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RecommendationEngine {

    @Autowired
    private GeminiService geminiService;

    public AdvisoryResponse getAdvisory(String cityName, double temp, int humidity, double windSpeed, String description) {
        List<String> recommendations = new ArrayList<>();
        List<String> alerts = new ArrayList<>();
        String source = "Rule Engine Fallback";

        // Try getting AI recommendations first
        String aiResponse = geminiService.generateWeatherAdvisory(cityName, temp, humidity, windSpeed, description);
        if (aiResponse != null && !aiResponse.trim().isEmpty()) {
            String[] parts = aiResponse.split(";");
            for (String part : parts) {
                if (!part.trim().isEmpty()) {
                    recommendations.add(part.trim().replaceAll("^\\s*-\\s*", "")); // Clean bullet points if any
                }
            }
            source = "Gemini AI Engine";
        }

        // Always check warning alerts (Heavy Rain, Heat Wave, Thunderstorm, Strong Wind, Cold Wave)
        String descLower = description.toLowerCase();
        if (temp > Constants.HEATWAVE_TEMP_THRESHOLD) {
            alerts.add(Constants.ALERT_HEATWAVE);
        } else if (temp < Constants.COLDWAVE_TEMP_THRESHOLD) {
            alerts.add(Constants.ALERT_COLDWAVE);
        }

        if (descLower.contains("rain") || descLower.contains("drizzle") || descLower.contains("shower")) {
            alerts.add(Constants.ALERT_RAIN);
        }

        if (descLower.contains("thunder") || descLower.contains("storm")) {
            alerts.add(Constants.ALERT_THUNDERSTORM);
        }

        if (windSpeed > Constants.STRONG_WIND_THRESHOLD) {
            alerts.add(Constants.ALERT_WIND);
        }

        // If AI was not configured or failed, generate rule-based recommendations
        if (recommendations.isEmpty()) {
            if (temp > Constants.HEATWAVE_TEMP_THRESHOLD) {
                recommendations.add("Avoid outdoor work and stay hydrated.");
            } else if (temp < Constants.COLDWAVE_TEMP_THRESHOLD) {
                recommendations.add("Wear warm clothing.");
            } else {
                recommendations.add("Temperature is pleasant. Good for outdoor activities.");
            }

            if (descLower.contains("rain") || descLower.contains("drizzle") || descLower.contains("shower")) {
                recommendations.add("Carry an umbrella.");
            }

            if (humidity > Constants.HUMIDITY_HIGH_THRESHOLD) {
                recommendations.add("High humidity detected. Stay cool.");
            }

            if (windSpeed > Constants.STRONG_WIND_THRESHOLD) {
                recommendations.add("Strong winds. Avoid high places and secure loose items.");
            }

            if (descLower.contains("thunder") || descLower.contains("storm")) {
                recommendations.add("Thunderstorm alert. Seek indoor shelter immediately.");
            }
        }

        return new AdvisoryResponse(cityName, recommendations, alerts, source);
    }
}
