package com.weatheradvisor.agent.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeatherResponse {
    private String cityName;
    private Double temperature;
    private Double tempMin;
    private Double tempMax;
    private Integer humidity;
    private Double windSpeed;
    private Integer pressure;
    private Integer visibility;
    private Long sunrise;
    private Long sunset;
    private String description;
    private String icon;
    private LocalDateTime lastUpdatedTime;
    
    private List<String> advisories;
    private List<String> activeAlerts;
    private List<String> farmerAdvice;
    private boolean isFavorite;
}
