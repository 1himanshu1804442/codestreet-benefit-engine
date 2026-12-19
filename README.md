# CodeStreet 2026 - Card Benefit Activation Engine

[![CI](https://github.com/1himanshu1804442/codestreet-benefit-engine/actions/workflows/ci.yml/badge.svg)](https://github.com/1himanshu1804442/codestreet-benefit-engine/actions/workflows/ci.yml)

A hackathon prototype that evaluates credit card transactions against configurable benefit rules (e.g., Purchase Protection), generates plain-language justifications and pre-filled claim drafts via the Gemini API, and displays detected benefits in a React dashboard.

## Repository Structure

- `benefit-engine/` — Spring Boot 3.2.5 (Java 17) backend with Spring Data JPA, PostgreSQL driver, configurable rules engine (`BenefitDetectionService`), Gemini API integration (`GeminiService`), and unit tests.
- `frontend/` — React 19 + Vite dashboard showing detected benefits and claim submission controls. Falls back to demo data if the backend is unreachable.

## Prerequisites

- **Java 17+** and **Maven 3.9+**
- **PostgreSQL** on `localhost:5432` with database `benefitengine` (override via `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`)
- **Node.js 20+** (for the React frontend)
- **Gemini API key** (optional — falls back to deterministic copy if unset)

## Running Locally

### Backend
```bash
cd benefit-engine
mvn spring-boot:run
```
Runs on `http://localhost:8080` and seeds sample data from `src/main/resources/data.sql`.

### Frontend
```bash
cd frontend
npm install
npm run dev
```

## API Endpoints

- `GET /api/transactions` — List transactions.
- `POST /api/transactions` — Save a transaction and evaluate benefit eligibility.
- `GET /api/benefits` — List detected benefits.
- `POST /api/claims/{benefitId}` — Mark a detected benefit as `CLAIMED` (`404` if missing).

## Running Tests

```bash
mvn -f benefit-engine/pom.xml test
```

## Notes

- `Claim.java` exists in `benefit-engine/src/main/java/com/amex/benefitengine/model/` as a standalone model class and is not yet wired to its own repository or endpoint.