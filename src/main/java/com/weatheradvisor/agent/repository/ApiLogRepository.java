package com.weatheradvisor.agent.repository;

import com.weatheradvisor.agent.model.ApiLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ApiLogRepository extends JpaRepository<ApiLog, Long> {
    List<ApiLog> findTop100ByOrderByTimestampDesc();

    @Query("SELECT a.endpoint, COUNT(a), AVG(a.responseTimeMs) FROM ApiLog a GROUP BY a.endpoint")
    List<Object[]> findApiUsageStats();
}
