package com.weatheradvisor.agent.service;

import com.weatheradvisor.agent.model.AlertLog;
import com.weatheradvisor.agent.model.User;
import com.weatheradvisor.agent.repository.AlertLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationService {

    @Autowired
    private AlertLogRepository alertLogRepository;

    @Autowired
    private EmailService emailService;

    public void triggerAlert(User user, String cityName, String alertType, String message) {
        // Save to DB log
        AlertLog log = new AlertLog();
        log.setUser(user);
        log.setCityName(cityName);
        log.setAlertType(alertType);
        log.setMessage(message);
        log.setTriggeredAt(LocalDateTime.now());
        alertLogRepository.save(log);

        // Send simulated email
        if (user != null && user.getEmail() != null) {
            emailService.sendWeatherAlert(user.getEmail(), cityName, alertType, message);
        }
    }
}
