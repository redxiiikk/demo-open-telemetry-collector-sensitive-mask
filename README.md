# OpenTelemetry Collector Sensitive Data Masking Demo

A demonstration project showcasing how to use OpenTelemetry Collector's Transform Processor to mask sensitive information in logs before they are stored in Elasticsearch.

## Overview

This project demonstrates a complete observability stack that automatically masks sensitive data (passwords, API keys, credit card numbers, emails, etc.) from application logs using OpenTelemetry Collector's transformation capabilities. The stack includes:

- **Spring Boot Application** - A sample Kotlin-based REST API that generates logs containing sensitive information
- **OpenTelemetry Java Agent** - Automatically instruments the application and collects telemetry data
- **OpenTelemetry Collector** - Receives, processes, and transforms telemetry data with sensitive data masking
- **Elasticsearch** - Stores the processed logs, metrics, and traces
- **Kibana** - Provides visualization and analysis interface for observability data

## Architecture

```
┌─────────────────┐
│  Spring Boot    │
│  Application    │
│  (with OTel     │
│   Java Agent)   │
└────────┬────────┘
         │ OTLP (gRPC)
         ↓
┌─────────────────────────────────┐
│  OpenTelemetry Collector        │
│  ┌───────────────────────────┐  │
│  │  Transform Processor      │  │
│  │  - Mask passwords         │  │
│  │  - Mask API keys          │  │
│  │  - Mask credit cards      │  │
│  │  - Mask emails            │  │
│  └───────────────────────────┘  │
└────────┬────────────────────────┘
         │
         ↓
┌─────────────────┐      ┌─────────────────┐
│  Elasticsearch  │◄─────┤     Kibana      │
│                 │      │                 │
└─────────────────┘      └─────────────────┘
```

## Quick Start

### Prerequisites

- Docker and Docker Compose

### 1. Start the Stack

```bash
docker-compose up -d
```

Wait for all services to become healthy (approximately 1-2 minutes).

### 2. Verify Services

Check service status:
```bash
docker-compose ps
```

All services should show status as "healthy" or "running".

### 3. Generate Test Logs

Send requests to the application to generate logs with sensitive data:

```bash
# Single request
curl http://localhost:8080/hello

# Multiple requests
for i in {1..10}; do curl http://localhost:8080/hello; done
```

### 4. View Masked Logs in Kibana

1. Open Kibana: http://localhost:5601
2. Create a data view:
   - Name: `OpenTelemetry Logs`
   - Index pattern: `otel-logs-*`
   - Timestamp field: `@timestamp`
3. Go to **Analytics** → **Discover**
4. Select the `OpenTelemetry Logs` data view
5. Observe that sensitive data has been masked:
   - `password=123456` → `password=REDACTED`
   - `apiKey=this-is-a-api-key` → `apiKey=REDACTED`
   - `creditCardNumber=1234567890123456` → `creditCardNumber=REDACTED`
   - `test@test.com` → `REDACTED@REDACTED`

## How It Works

### Sensitive Data Masking Implementation

The sensitive data masking is implemented using the **OpenTelemetry Collector Transform Processor** with OTTL (OpenTelemetry Transformation Language).

#### Configuration (`otel-collector-config.yml`)

```yaml
processors:
  transform:
    error_mode: ignore
    log_statements:
      - context: log
        statements:
          - replace_pattern(body, "password=\\S+", "password=REDACTED")
          - replace_pattern(body, "apiKey=\\S+", "apiKey=REDACTED")
          - replace_pattern(body, "\\bcreditCardNumber\\b\\s*[=:]\\s*\\d+", "creditCardNumber=REDACTED")
          - replace_pattern(body, "\\b([a-zA-Z0-9._%+-]+)@([a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})", "REDACTED@REDACTED")
```

#### How Transform Processor Works

1. **Receives Logs**: The collector receives logs from the Spring Boot application via OTLP protocol
2. **Applies Transformations**: Before storing logs, the transform processor:
   - Scans log body for sensitive patterns using regex
   - Replaces matched patterns with "REDACTED" placeholders
   - Preserves log structure and other attributes
3. **Exports to Elasticsearch**: The masked logs are then sent to Elasticsearch for storage

## Configuration Files

### Key Files

- `compose.yml` - Docker Compose configuration for all services
- `otel-collector-config.yml` - OpenTelemetry Collector configuration with transform processor
- `app/Dockerfile` - Application container with OpenTelemetry Java Agent
- `app/src/main/kotlin/.../Application.kt` - Sample application generating logs

### OpenTelemetry Java Agent

The Java agent is automatically downloaded in the Dockerfile:

```dockerfile
ADD https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v2.22.0/opentelemetry-javaagent.jar .
ENTRYPOINT ["java", "-javaagent:/app/opentelemetry-javaagent.jar", "-jar", "app.jar"]
```

The agent automatically instruments the application and sends telemetry to the collector via environment variables configured in `compose.yml`.

## Customization

### Adding More Masking Rules

Edit `otel-collector-config.yml` and add new patterns to the transform processor:

```yaml
processors:
  transform:
    log_statements:
      - context: log
        statements:
          # Add your custom patterns here
          - replace_pattern(body, "ssn=\\d{3}-\\d{2}-\\d{4}", "ssn=REDACTED")
          - replace_pattern(body, "token=[\\w-]+", "token=REDACTED")
```

After modifying the configuration:

```bash
docker-compose restart otel-collector
```

## Technologies Used

- **OpenTelemetry Collector Contrib** v0.141.0
- **Elasticsearch** 9.2.2
- **Kibana** 9.2.2
- **OpenTelemetry Java Agent** v2.22.0
- **Spring Boot** 4.0.0
- **Kotlin** 2.2.21
- **Java** 21

## References

- [OpenTelemetry Collector](https://opentelemetry.io/docs/collector/)
- [Transform Processor Documentation](https://github.com/open-telemetry/opentelemetry-collector-contrib/tree/main/processor/transformprocessor)
- [OTTL Language Specification](https://github.com/open-telemetry/opentelemetry-collector-contrib/blob/main/pkg/ottl/LANGUAGE.md)
- [OpenTelemetry Java Instrumentation](https://github.com/open-telemetry/opentelemetry-java-instrumentation)
- [Elastic Stack Documentation](https://www.elastic.co/guide/index.html)
