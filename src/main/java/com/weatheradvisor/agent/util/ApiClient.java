package com.weatheradvisor.agent.util;

import com.weatheradvisor.agent.model.ApiLog;
import com.weatheradvisor.agent.repository.ApiLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;

import java.util.Map;

@Component
public class ApiClient {

    public static class Response {
        private final int statusCode;
        private final String body;

        public Response(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getBody() {
            return body;
        }
    }

    @Autowired
    private ApiLogRepository apiLogRepository;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public String get(String url) throws Exception {
        return executeWithRetry(url, "GET", null);
    }

    public String post(String url, String jsonBody) throws Exception {
        return executeWithRetry(url, "POST", jsonBody);
    }

    public Response post(String url, String jsonBody, Map<String, String> headers) throws Exception {
        int maxRetries = 3;
        int retryDelayMs = 1000;
        Exception lastException = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            long startTime = System.currentTimeMillis();
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder().uri(URI.create(url));

            if (headers != null) {
                headers.forEach(requestBuilder::header);
            }
            requestBuilder.POST(HttpRequest.BodyPublishers.ofString(jsonBody));

            HttpRequest request = requestBuilder.build();

            try {
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                long duration = System.currentTimeMillis() - startTime;
                
                // Log the API call
                logApiCall(url, response.statusCode(), duration);

                return new Response(response.statusCode(), response.body());
            } catch (Exception e) {
                long duration = System.currentTimeMillis() - startTime;
                logApiCall(url, 500, duration);
                lastException = e;
                if (attempt < maxRetries) {
                    Thread.sleep(retryDelayMs * attempt); // exponential backoff
                }
            }
        }
        throw new RuntimeException("API call failed after " + maxRetries + " attempts. Last error: " + lastException.getMessage(), lastException);
    }

    private String executeWithRetry(String url, String method, String jsonBody) throws Exception {
        int maxRetries = 3;
        int retryDelayMs = 1000;
        Exception lastException = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            long startTime = System.currentTimeMillis();
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder().uri(URI.create(url));

            if ("POST".equalsIgnoreCase(method)) {
                requestBuilder.header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody));
            } else {
                requestBuilder.GET();
            }

            HttpRequest request = requestBuilder.build();

            try {
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                long duration = System.currentTimeMillis() - startTime;
                
                // Log the API call
                logApiCall(url, response.statusCode(), duration);

                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    return response.body();
                } else {
                    throw new RuntimeException("API response error: HTTP status code " + response.statusCode() + " Content: " + response.body());
                }
            } catch (Exception e) {
                long duration = System.currentTimeMillis() - startTime;
                logApiCall(url, 500, duration);
                lastException = e;
                if (attempt < maxRetries) {
                    Thread.sleep(retryDelayMs * attempt); // exponential backoff
                }
            }
        }
        throw new RuntimeException("API call failed after " + maxRetries + " attempts. Last error: " + lastException.getMessage(), lastException);
    }

    private void logApiCall(String url, int statusCode, long durationMs) {
        try {
            // Strip API keys or credentials for display
            String sanitizedUrl = url.replaceAll("appid=[a-zA-Z0-9]+", "appid=HIDDEN")
                    .replaceAll("key=[a-zA-Z0-9_-]+", "key=HIDDEN");
            
            ApiLog log = new ApiLog();
            log.setEndpoint(sanitizedUrl);
            log.setStatusCode(statusCode);
            log.setResponseTimeMs(durationMs);
            log.setTimestamp(LocalDateTime.now());
            apiLogRepository.save(log);
        } catch (Exception e) {
            System.err.println("Failed to save API log: " + e.getMessage());
        }
    }
}
