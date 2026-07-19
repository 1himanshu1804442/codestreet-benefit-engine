# CodeStreet 2026 - Card Benefit Activation Engine

## Overview
This is a prototype built for the American Express CodeStreet 2026 Hackathon. It automatically detects when a card member's purchase qualifies for a benefit (e.g., Purchase Protection) and generates a pre-filled claim using the Gemini API.

## Architecture
- **Backend**: Java 17, Spring Boot 3, Spring Data JPA, PostgreSQL (or H2 for local MVP).
- **Rules Engine**: A simple configurable SQL-backed rule engine matching transactions to benefit thresholds.
- **Reasoning Layer**: Gemini API is used to evaluate the candidate transaction and generate a transparent, human-readable justification and claim draft.

*Note on Scalability: In a production environment, the REST endpoint for transaction ingestion would be replaced with a Kafka consumer, processing streaming events in real-time. The core rules engine and reasoning layer would remain identical.*

## Setup & Running Locally

1. **Database Setup**
   Ensure PostgreSQL is running locally on port 5432 with a database named `benefitengine` and credentials `postgres`/`postgres`.

2. **Environment Variables**
   The application requires the Gemini API key to function. Set it as an environment variable before running:
   
   **Windows (PowerShell)**:
   ```powershell
   $env:GEMINI_API_KEY="your-api-key-here"
   ```
   **Mac/Linux**:
   ```bash
   export GEMINI_API_KEY="your-api-key-here"
   ```

3. **Run the Backend**
   ```bash
   ./mvnw spring-boot:run
   ```
   The backend will start on `http://localhost:8080`. Seed data is automatically loaded via `data.sql` upon startup.
