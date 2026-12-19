# Benefit Engine Backend

Spring Boot 3.2.5 (Java 17) backend for the CodeStreet 2026 Card Benefit Activation Engine prototype. See the [root README](../README.md) for the full overview.

## Setup & Running Locally

1. Start PostgreSQL on port `5432` with database `benefitengine` (`postgres`/`postgres`), or override via `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD`.
2. Optionally set `GEMINI_API_KEY` (if unset, `GeminiService` returns deterministic fallback text without failing startup):
   ```powershell
   $env:GEMINI_API_KEY="your-api-key-here"
   ```
   ```bash
   export GEMINI_API_KEY="your-api-key-here"
   ```
3. Run the backend or tests:
   ```bash
   mvn spring-boot:run
   mvn test
   ```