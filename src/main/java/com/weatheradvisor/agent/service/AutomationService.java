package com.weatheradvisor.agent.service;

import com.weatheradvisor.agent.model.Favorite;
import com.weatheradvisor.agent.model.User;
import com.weatheradvisor.agent.model.Weather;
import com.weatheradvisor.agent.repository.FavoriteRepository;
import com.weatheradvisor.agent.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AutomationService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private NotificationService notificationService;

    public void runAutomationCycle() {
        System.out.println("Starting background automation cycle: refreshing weather and evaluating safety alerts...");
        
        List<String> distinctCities = favoriteRepository.findDistinctCityNames();
        if (distinctCities.isEmpty()) {
            System.out.println("No cities currently in users' favorites list. Skipping automation run.");
            return;
        }

        for (String city : distinctCities) {
            try {
                // Fetching weather updates local database cache
                Weather weather = weatherService.getWeatherForCity(city);
                
                // Get all users who favorited this city
                List<Favorite> favoritesForCity = favoriteRepository.findAll().stream()
                        .filter(f -> f.getCityName().equalsIgnoreCase(city))
                        .toList();

                for (Favorite favorite : favoritesForCity) {
                    User user = favorite.getUser();
                    evaluateAndTriggerAlerts(user, weather);
                }
            } catch (Exception e) {
                System.err.println("Automation error processing city '" + city + "': " + e.getMessage());
            }
        }
        System.out.println("Completed automation cycle successfully.");
    }

    private void evaluateAndTriggerAlerts(User user, Weather weather) {
        String city = weather.getCityName();
        String descLower = weather.getDescription().toLowerCase();
        double temp = weather.getTemperature();
        double wind = weather.getWindSpeed();
        double humidity = weather.getHumidity();

        // 1. Heat Wave
        if (temp > Constants.HEATWAVE_TEMP_THRESHOLD) {
            notificationService.triggerAlert(user, city, Constants.ALERT_HEATWAVE, 
                    String.format("Extreme temperature detected: %.1f°C. Avoid outdoor activity and keep hydrated.", temp));
        }
        
        // 2. Cold Wave
        if (temp < Constants.COLDWAVE_TEMP_THRESHOLD) {
            notificationService.triggerAlert(user, city, Constants.ALERT_COLDWAVE, 
                    String.format("Low temperature warning: %.1f°C. Wear warm, layered clothing.", temp));
        }

        // 3. Heavy Rain
        if (descLower.contains("rain")) {
            notificationService.triggerAlert(user, city, Constants.ALERT_RAIN, 
                    "Heavy rain detected. Potential street flooding. Carry an umbrella.");
        }

        // 4. Thunderstorm
        if (descLower.contains("thunder") || descLower.contains("storm")) {
            notificationService.triggerAlert(user, city, Constants.ALERT_THUNDERSTORM, 
                    "Severe thunderstorm warning. Avoid using electronic items and stay indoors.");
        }

        // 5. Strong Wind
        if (wind > Constants.STRONG_WIND_THRESHOLD) {
            notificationService.triggerAlert(user, city, Constants.ALERT_WIND, 
                    String.format("Strong winds warning: %.1f km/h. Avoid outdoor activities.", wind));
        }
        // 6. High Humidity
if (humidity > 85) {
    notificationService.triggerAlert(
            user,
            city,
            "High Humidity",
            String.format(
                    "High humidity detected: %.0f%%. Stay hydrated and avoid excessive outdoor activity.",
                    humidity));
}



// 8. Fog Alert
if (descLower.contains("fog")) {
    notificationService.triggerAlert(
            user,
            city,
            "Fog Alert",
            "Fog detected. Visibility may be low. Drive carefully.");
}

// 9. Snow Alert
if (descLower.contains("snow")) {
    notificationService.triggerAlert(
            user,
            city,
            "Snow Alert",
            "Snowfall detected. Travel carefully and stay warm.");
}
    }
}
