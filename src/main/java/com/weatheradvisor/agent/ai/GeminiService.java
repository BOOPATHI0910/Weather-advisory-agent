package com.weatheradvisor.agent.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.weatheradvisor.agent.util.ApiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    @Value("${gemini.api.key}")
    private String grokApiKey;

    @Value("${gemini.api.url}")
    private String grokApiUrl;

    @Autowired
    private ApiClient apiClient;

    @Autowired
    private ObjectMapper objectMapper;

    public String generateWeatherAdvisory(String cityName, double temp, int humidity, double windSpeed, String description) {
        if (grokApiKey == null || grokApiKey.trim().isEmpty()) {
            log.warn("Grok API key not configured. Falling back to rule engine.");
            return null;
        }

        try {
            String prompt = String.format(
                    "You are a weather advisory assistant. For the city of %s, the weather is as follows: " +
                    "Temperature: %.1f°C, Humidity: %d%%, Wind Speed: %.1f km/h, Description: %s. " +
                    "Generate 3 short, actionable advisory points for this weather (e.g. what to wear, outdoor activity warnings, travel tips). " +
                    "Separate the points with semi-colons (;) and do not number them. Keep them concise and under 15 words each.",
                    cityName, temp, humidity, windSpeed, description
            );

            // Build OpenAI-compatible chat completions request (Grok uses this format)
            ObjectNode rootNode = objectMapper.createObjectNode();
            rootNode.put("model", "grok-3-mini");
            ArrayNode messages = rootNode.putArray("messages");
            ObjectNode userMessage = objectMapper.createObjectNode();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            messages.add(userMessage);

            String payload = objectMapper.writeValueAsString(rootNode);

            Map<String, String> headers = Map.of(
                    "Content-Type", "application/json",
                    "Authorization", "Bearer " + grokApiKey
            );

            ApiClient.Response response = apiClient.post(grokApiUrl, payload, headers);

            if (response.getStatusCode() != 200) {
                log.error("Grok API returned status {}: {}", response.getStatusCode(), response.getBody());
                return null;
            }

            JsonNode responseJson = objectMapper.readTree(response.getBody());
            JsonNode choices = responseJson.get("choices");

            if (choices == null || !choices.isArray() || choices.isEmpty()) {
                log.warn("Grok returned no choices for city {}", cityName);
                return null;
            }

            JsonNode message = choices.get(0).get("message");
            if (message == null || message.get("content") == null) {
                log.warn("Grok response missing message content for city {}", cityName);
                return null;
            }

            return message.get("content").asText();

        } catch (Exception e) {
            log.error("Grok API error for city {}: {}", cityName, e.getMessage(), e);
            return null;
        }
    }
}