# Weather Advisory Agent

An AI-powered Weather Advisory Web Application that automatically pulls live weather data for searched cities and computes intelligent safety alerts and advisory actions. 

---

## 🚀 Key Features

1. **User Authentication:** Forms-based login with a JWT security filter intercepting cookies/headers. Includes default accounts.
2. **Interactive Weather Dashboard:** Search any city to fetch live parameters (temp, wind, visibility, pressure, humidity, sunrise, sunset, description).
3. **Safety Alarm Engine:** Automatically checks for five core warnings: Heavy Rain, Heat Wave, Thunderstorm, Strong Wind, and Cold Wave.
4. **AI Recommendation System:** Computes user recommendations using the **Google Gemini API** (with a rules-based parser fallback if no key is configured).
5. **Interactive Data Charts:** Hourly temperature and humidity trend chart visualizations using Chart.js.
6. **Background Automation System:** Runs a scheduled thread every 10 minutes to auto-refresh weather parameters for users' favorite cities and log extreme warnings.
7. **Admin Dashboard:** Access-restricted panel displaying JVM health charts, query frequencies, API endpoint logs, and user deletion tools.

---

## 🛠️ Technology Stack

- **Backend:** Java 17, Spring Boot 3.2.5, Spring Security, Spring MVC, Spring Data JPA
- **Database:** MySQL 8.x
- **Build Tool:** Maven
- **Frontend:** HTML5, CSS3 (Vanilla glassmorphic variables), JavaScript (ES6, AJAX, Chart.js), Bootstrap 5, Thymeleaf Template Engine

---

## ⚙️ Configuration & Installation

### 1. Database Setup
Ensure you have a running MySQL server.
Create a database named `weather_advisory`:
```sql
CREATE DATABASE weather_advisory;
```

### 2. Configure Properties
Open `src/main/resources/application.properties` and configure:
- **MySQL login credentials:**
  ```properties
  spring.datasource.username=YOUR_MYSQL_USERNAME
  spring.datasource.password=YOUR_MYSQL_PASSWORD
  ```
- **API Keys (Optional):**
  If left blank, the application will run in **MOCK mode** automatically, providing realistic simulated weather data for searched cities, and rules-based advisor recommendations.
  ```properties
  weather.api.key=YOUR_OPENWEATHERMAP_API_KEY
  gemini.api.key=YOUR_GEMINI_API_KEY
  ```

---

## 📦 How to Build and Run

### Step 1: Compile the Project
Using Maven, compile and package the source code:
```bash
mvn clean package
```

### Step 2: Run the Executable JAR
Locate the generated JAR file in the `target` directory and run it:
```bash
java -jar target/agent-1.0.0.jar
```
The application will boot up on port `8080`.

### Step 3: Access in Web Browser
Open your browser and navigate to:
[http://localhost:8080](http://localhost:8080)

---

## 🔑 Default Credentials for Testing

The system automatically populates two testing accounts at startup:

| Account Type | Username | Password | Email |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | `admin@weatheradvisor.com` |
| **Standard User** | `user` | `admin123` | `user@weatheradvisor.com` |

---

## 📁 Directory Structure
```
weather-advisory-agent/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/weatheradvisor/agent/
│   │   │   ├── AgentApplication.java
│   │   │   ├── config/             # SecurityConfig.java, WebConfig.java
│   │   │   ├── controller/         # AuthController, DashboardController, WeatherController...
│   │   │   ├── model/              # User, Weather, Favorite, SearchHistory, AlertLog, ApiLog
│   │   │   ├── repository/         # JPA repositories
│   │   │   ├── service/            # UserService, WeatherService, AdvisoryService, EmailService...
│   │   │   ├── dto/                # LoginRequest, RegisterRequest, WeatherResponse, AdvisoryResponse
│   │   │   ├── exception/          # GlobalExceptionHandler
│   │   │   ├── scheduler/          # WeatherScheduler
│   │   │   ├── util/               # ApiClient, Constants
│   │   │   └── ai/                 # GeminiService, RecommendationEngine
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── schema.sql          # DB schema
│   │       ├── data.sql            # Initial seeding
│   │       ├── static/             # style.css, main.js
│   │       └── templates/          # dashboard.html, login.html, register.html...
└── README.md
```
