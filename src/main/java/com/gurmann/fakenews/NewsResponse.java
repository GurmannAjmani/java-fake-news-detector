package com.gurmann.fakenews;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class NewsResponse {

    // From Python FastAPI backend
    private String label;           // "FAKE" or "REAL"
    private double confidence;      // e.g. 0.92
    private String reliabilityScore; // "HIGH", "MEDIUM", "LOW"

    // Enriched by this Java gateway
    private String source;
    private String url;
    private boolean cached;
    private Instant processedAt;
    private long latencyMs;

    // Human-readable verdict
    private String verdict;
}
