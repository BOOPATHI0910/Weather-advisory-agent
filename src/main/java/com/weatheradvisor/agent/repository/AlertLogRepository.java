package com.weatheradvisor.agent.repository;

import com.weatheradvisor.agent.model.AlertLog;
import com.weatheradvisor.agent.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AlertLogRepository extends JpaRepository<AlertLog, Long> {
    List<AlertLog> findByUserOrderByTriggeredAtDesc(User user);
    List<AlertLog> findTop20ByUserOrderByTriggeredAtDesc(User user);
    List<AlertLog> findAllByOrderByTriggeredAtDesc();
}
