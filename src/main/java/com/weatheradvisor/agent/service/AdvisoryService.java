package com.weatheradvisor.agent.service;

import com.weatheradvisor.agent.dto.AdvisoryResponse;
import com.weatheradvisor.agent.ai.RecommendationEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdvisoryService {

    @Autowired
    private RecommendationEngine recommendationEngine;

    public AdvisoryResponse getAdvisory(String cityName, double temp, int humidity, double windSpeed, String description) {
        return recommendationEngine.getAdvisory(cityName, temp, humidity, windSpeed, description);
    }
}
