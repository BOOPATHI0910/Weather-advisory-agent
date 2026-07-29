package com.weatheradvisor.agent.repository;

import com.weatheradvisor.agent.model.Weather;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WeatherRepository extends JpaRepository<Weather, String> {
    Optional<Weather> findByCityNameIgnoreCase(String cityName);
}
