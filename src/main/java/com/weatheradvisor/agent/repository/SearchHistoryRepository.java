package com.weatheradvisor.agent.repository;

import com.weatheradvisor.agent.model.SearchHistory;
import com.weatheradvisor.agent.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    List<SearchHistory> findByUserOrderBySearchedAtDesc(User user);
    List<SearchHistory> findTop10ByUserOrderBySearchedAtDesc(User user);
    void deleteByUser(User user);

    @Query("SELECT s.cityName, COUNT(s) FROM SearchHistory s GROUP BY s.cityName ORDER BY COUNT(s) DESC")
    List<Object[]> findTopSearchedCities();
}
