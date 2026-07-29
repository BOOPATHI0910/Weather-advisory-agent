package com.weatheradvisor.agent.controller;

import com.weatheradvisor.agent.dto.AdvisoryResponse;
import com.weatheradvisor.agent.dto.WeatherResponse;
import com.weatheradvisor.agent.model.Favorite;
import com.weatheradvisor.agent.model.SearchHistory;
import com.weatheradvisor.agent.model.User;
import com.weatheradvisor.agent.model.Weather;
import com.weatheradvisor.agent.repository.FavoriteRepository;
import com.weatheradvisor.agent.repository.SearchHistoryRepository;
import com.weatheradvisor.agent.service.AdvisoryService;
import com.weatheradvisor.agent.service.UserService;
import com.weatheradvisor.agent.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.weatheradvisor.agent.service.FarmerAdvisoryService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Controller
@RequestMapping("/weather")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private AdvisoryService advisoryService;

    @Autowired
    private FarmerAdvisoryService farmerAdvisoryService;

    @Autowired
    private UserService userService;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userService.findByUsername(username);
    }

    @GetMapping("/search")
    @ResponseBody
    public ResponseEntity<?> searchWeather(@RequestParam("city") String city) {
        if (city == null || city.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("City name must not be empty");
        }

        try {
            User user = getCurrentUser();
            
            // 1. Get Live or Cached Weather details
            Weather weather = weatherService.getWeatherForCity(city);
            
            // 2. Automatically log to Search History
            SearchHistory history = new SearchHistory();
            history.setUser(user);
            history.setCityName(weather.getCityName());
            history.setSearchedAt(LocalDateTime.now());
            searchHistoryRepository.save(history);

            // 3. Get AI/Rule advisories
            AdvisoryResponse advisory = advisoryService.getAdvisory(
                    weather.getCityName(),
                    weather.getTemperature(),
                    weather.getHumidity(),
                    weather.getWindSpeed(),
                    weather.getDescription()
            );

            // 4. Check if city is favorited by the user
            boolean isFavorite = favoriteRepository.existsByUserAndCityNameIgnoreCase(user, weather.getCityName());

            // 5. Construct composite response DTO
            WeatherResponse response = new WeatherResponse();
            response.setCityName(weather.getCityName());
            response.setTemperature(weather.getTemperature());
            response.setTempMin(weather.getTempMin());
            response.setTempMax(weather.getTempMax());
            response.setHumidity(weather.getHumidity());
            response.setWindSpeed(weather.getWindSpeed());
            response.setPressure(weather.getPressure());
            response.setVisibility(weather.getVisibility());
            response.setSunrise(weather.getSunrise());
            response.setSunset(weather.getSunset());
            response.setDescription(weather.getDescription());
            response.setIcon(weather.getIcon());
            response.setLastUpdatedTime(weather.getLastUpdatedTime());
            
            response.setAdvisories(advisory.getRecommendations());

response.setActiveAlerts(advisory.getAlerts());

List<String> farmerAdvice = farmerAdvisoryService.getAdvice(
        weather.getTemperature(),
        weather.getHumidity(),
        weather.getWindSpeed(),
        weather.getDescription()
);

System.out.println("Farmer Advice = " + farmerAdvice);

response.setFarmerAdvice(farmerAdvice);

response.setFavorite(isFavorite);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error searching weather: " + e.getMessage());
        }
    }

    @PostMapping("/favorite/toggle")
    @ResponseBody
    @Transactional
    public ResponseEntity<?> toggleFavorite(@RequestParam("city") String city) {
        if (city == null || city.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("City name is required");
        }

        User user = getCurrentUser();
        boolean exists = favoriteRepository.existsByUserAndCityNameIgnoreCase(user, city);
        
        Map<String, Object> result = new HashMap<>();
        if (exists) {
            favoriteRepository.deleteByUserAndCityNameIgnoreCase(user, city);
            result.put("isFavorite", false);
            result.put("message", city + " removed from favorites");
        } else {
            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setCityName(city);
            favorite.setCreatedAt(LocalDateTime.now());
            favoriteRepository.save(favorite);
            result.put("isFavorite", true);
            result.put("message", city + " added to favorites");
        }
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/history/delete/{id}")
    @ResponseBody
    @Transactional
    public ResponseEntity<?> deleteHistoryItem(@PathVariable("id") Long id) {
        User user = getCurrentUser();
        SearchHistory item = searchHistoryRepository.findById(id).orElse(null);
        
        if (item == null) {
            return ResponseEntity.status(404).body("Item not found");
        }
        
        if (!item.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Access denied");
        }
        
        searchHistoryRepository.delete(item);
        return ResponseEntity.ok("Search history item deleted");
    }
}
