package com.gurmann.fakenews;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.Map;

@Service
@Slf4j
public class NewsAnalysisService {

    private final RestClient restClient;

    @Value("${fakenews.backend.url:http://localhost:8000}")
    private String backendUrl;

    public NewsAnalysisService() {
        this.restClient = RestClient.create();
    }

    /**
     * Calls the Python FastAPI backend and enriches the response.
     * Results are cached by article text to avoid redundant inference calls.
     */
    @Cacheable(value = "newsResults", key = "#request.text.hashCode()")
    public NewsResponse analyze(NewsRequest request) {
        long start = System.currentTimeMillis();

        log.info("Forwarding article to Python backend (source={})", request.getSource());

        try {
            // Call the Python FastAPI /predict endpoint
            @SuppressWarnings("unchecked")
            Map<String, Object> backendResponse = restClient.post()
                    .uri(backendUrl + "/predict")
                    .header("Content-Type", "application/json")
                    .body(Map.of("text", request.getText()))
                    .retrieve()
                    .body(Map.class);

            long latency = System.currentTimeMillis() - start;

            if (backendResponse == null) {
                throw new RuntimeException("Empty response from Python backend");
            }

            String label = (String) backendResponse.getOrDefault("label", "UNKNOWN");
            double confidence = ((Number) backendResponse.getOrDefault("confidence", 0.0)).doubleValue();
            String reliabilityScore = mapReliabilityScore(confidence);

            log.info("Backend responded: label={} confidence={} latency={}ms", label, confidence, latency);

            return NewsResponse.builder()
                    .label(label)
                    .confidence(confidence)
                    .reliabilityScore(reliabilityScore)
                    .source(request.getSource())
                    .url(request.getUrl())
                    .cached(false)
                    .processedAt(Instant.now())
                    .latencyMs(latency)
                    .verdict(buildVerdict(label, confidence, request.getSource()))
                    .build();

        } catch (RestClientException e) {
            log.error("Failed to reach Python backend at {}: {}", backendUrl, e.getMessage());
            throw new BackendUnavailableException("Classifier backend is currently unavailable. Please try again later.");
        }
    }

    /**
     * Maps raw confidence score to a human-readable reliability tier.
     */
    private String mapReliabilityScore(double confidence) {
        if (confidence >= 0.85) return "HIGH";
        if (confidence >= 0.65) return "MEDIUM";
        return "LOW";
    }

    /**
     * Builds a plain-English verdict for end users.
     */
    private String buildVerdict(String label, double confidence, String source) {
        String sourcePart = (source != null && !source.isBlank()) ? " from " + source : "";
        String confPct = String.format("%.0f%%", confidence * 100);
        if ("FAKE".equalsIgnoreCase(label)) {
            return String.format("This article%s is likely FAKE (confidence: %s). Verify before sharing.", sourcePart, confPct);
        }
        return String.format("This article%s appears REAL (confidence: %s).", sourcePart, confPct);
    }
}
