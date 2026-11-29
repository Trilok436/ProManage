package com.ProManage.ProManage.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InngestService {

    @Value("${inngest.event.key:}")
    private String eventKey;

    private final ObjectMapper objectMapper;

    public void sendEvent(String eventName, Map<String, Object> data) {
        if (eventKey == null || eventKey.isBlank()) {
            return;
        }

        try {
            String body = objectMapper.writeValueAsString(Map.of(
                    "name", eventName,
                    "data", data
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.inngest.com/e/" + eventKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            System.err.println("Failed to send Inngest event (" + eventName + "): " + e.getMessage());
        }
    }
}
