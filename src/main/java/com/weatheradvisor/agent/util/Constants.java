package com.weatheradvisor.agent.util;

public class Constants {
    // Roles
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    // Alert Types
    public static final String ALERT_RAIN = "Heavy Rain";
    public static final String ALERT_HEATWAVE = "Heat Wave";
    public static final String ALERT_THUNDERSTORM = "Thunderstorm";
    public static final String ALERT_WIND = "Strong Wind";
    public static final String ALERT_COLDWAVE = "Cold Wave";

    // Weather thresholds for alerts
    public static final double HEATWAVE_TEMP_THRESHOLD = 35.0; // In Celsius
    public static final double COLDWAVE_TEMP_THRESHOLD = 15.0; // In Celsius
    public static final double STRONG_WIND_THRESHOLD = 20.0;    // In km/h (approx 5.5 m/s)
    public static final double STRONG_WIND_M_S_THRESHOLD = 5.5; // In m/s
    public static final double HUMIDITY_HIGH_THRESHOLD = 80.0;  // In percentage
    
    // Cookie / Headers
    public static final String JWT_COOKIE_NAME = "JWT_TOKEN";
}
