package com.weatheradvisor.agent.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "alert_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true) // Nullable if system-wide
    private User user;

    @Column(name = "city_name", nullable = false, length = 100)
    private String cityName;

    @Column(name = "alert_type", nullable = false, length = 50)
    private String alertType; // e.g. Heavy Rain, Heat Wave, Thunderstorm, Strong Wind, Cold Wave

    @Column(nullable = false, length = 255)
    private String message;

    @Column(name = "triggered_at", nullable = false)
    private LocalDateTime triggeredAt;

    @PrePersist
    protected void onCreate() {
        triggeredAt = LocalDateTime.now();
    }
}
