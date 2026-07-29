package com.weatheradvisor.agent.scheduler;

import com.weatheradvisor.agent.service.AutomationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class WeatherScheduler {

    @Autowired
    private AutomationService automationService;

    // Run automatically based on configured rate (default: 10 minutes)
    @Scheduled(fixedRateString = "${automation.refresh-rate-ms}", initialDelay = 10000)
    public void runAutomationTask() {
        try {
            automationService.runAutomationCycle();
        } catch (Exception e) {
            System.err.println("Scheduler error executing automation task: " + e.getMessage());
        }
    }
}
