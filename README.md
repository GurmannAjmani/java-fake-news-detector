# Fake News Detector — Java Spring Boot Bridge API

A Spring Boot REST API gateway that sits between clients and the [Python Fake News Detector](https://github.com/GurmannAjmani/fake-news-detector) FastAPI backend, adding caching, input validation, response enrichment, and structured error handling.

## Architecture

```
Client (Browser Extension / curl)
        │
        ▼
┌─────────────────────────────┐
│  Spring Boot Gateway (Java) │  ← this repo
│  - Input validation         │
│  - Result caching           │
│  - Response enrichment      │
│  - Error handling           │
└────────────┬────────────────┘
             │ REST (HTTP)
             ▼
┌─────────────────────────────┐
│  Python FastAPI Backend     │
│  - Random Forest classifier │
│  - TF-IDF + NLP pipeline   │
│  - /predict endpoint        │
└─────────────────────────────┘
```

## Running Locally

### Prerequisites
- Java 17+
- Maven 3.8+
- Python Fake News Detector running on port 8000

### Start the gateway
```bash
mvn spring-boot:run
```

Or with a custom backend URL:
```bash
FAKENEWS_BACKEND_URL=http://my-backend:8000 mvn spring-boot:run
```

### Example request
```bash
curl -X POST http://localhost:8080/api/v1/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "text": "Scientists discover cure for all diseases overnight...",
    "source": "Unknown Blog",
    "url": "https://example.com/article"
  }'
```

### Example response
```json
{
  "label": "FAKE",
  "confidence": 0.94,
  "reliabilityScore": "HIGH",
  "source": "Unknown Blog",
  "url": "https://example.com/article",
  "cached": false,
  "processedAt": "2026-05-22T10:30:00Z",
  "latencyMs": 87,
  "verdict": "This article from Unknown Blog is likely FAKE (confidence: 94%). Verify before sharing."
}
```

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/analyze` | Classify a news article |
| GET | `/api/v1/health` | Service liveness check |
| GET | `/actuator/health` | Spring Actuator health |
| GET | `/actuator/metrics` | JVM + HTTP metrics |

## Tech Stack
- Java 17, Spring Boot 3.2
- Spring Cache + Caffeine (in-memory result cache, 10-min TTL)
- Spring Validation (request validation)
- Spring Actuator (health + metrics)
- Lombok
