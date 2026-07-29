package com.weatheradvisor.agent.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "weather_cache")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Weather {
    @Id
    @Column(name = "city_name", nullable = false, length = 100)
    private String cityName;

    @Column(nullable = false)
    private Double temperature;

    @Column(name = "temp_min")
    private Double tempMin;

    @Column(name = "temp_max")
    private Double tempMax;

    @Column(nullable = false)
    private Integer humidity;

    @Column(name = "wind_speed", nullable = false)
    private Double windSpeed;

    @Column(nullable = false)
    private Integer pressure;

    @Column(nullable = false)
    private Integer visibility;

    @Column(nullable = false)
    private Long sunrise;

    @Column(nullable = false)
    private Long sunset;

    @Column(nullable = false, length = 100)
    private String description;

    @Column(nullable = false, length = 10)
    private String icon;

    @Column(name = "last_updated_time", nullable = false)
    private LocalDateTime lastUpdatedTime;
}
