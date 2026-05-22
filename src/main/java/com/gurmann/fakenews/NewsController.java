package com.gurmann.fakenews;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class NewsController {

    private final NewsAnalysisService analysisService;

    /**
     * POST /api/v1/analyze
     * Accepts article text, proxies to Python ML backend, returns enriched result.
     *
     * Example request:
     * {
     *   "text": "Scientists discover cure for all diseases overnight...",
     *   "source": "Unknown Blog",
     *   "url": "https://example.com/article"
     * }
     */
    @PostMapping("/analyze")
    public ResponseEntity<NewsResponse> analyze(@Valid @RequestBody NewsRequest request) {
        log.info("Received /analyze request (textLength={}, source={})",
                request.getText().length(), request.getSource());
        NewsResponse response = analysisService.analyze(request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/health
     * Simple liveness check beyond Spring Actuator.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "fake-news-bridge",
                "version", "1.0.0"
        ));
    }
}
