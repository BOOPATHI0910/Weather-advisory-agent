package com.weatheradvisor.agent.repository;

import com.weatheradvisor.agent.model.Favorite;
import com.weatheradvisor.agent.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUser(User user);
    Optional<Favorite> findByUserAndCityNameIgnoreCase(User user, String cityName);
    boolean existsByUserAndCityNameIgnoreCase(User user, String cityName);
    void deleteByUserAndCityNameIgnoreCase(User user, String cityName);

    @Query("SELECT DISTINCT f.cityName FROM Favorite f")
    List<String> findDistinctCityNames();
}
