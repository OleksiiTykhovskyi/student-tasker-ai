# Architecture Decision Records (ADR)

## ADR-001: Local Persistence with Jetpack Room (Lab 4)
Adopted Jetpack Room (SQLite) on Android to persist study query history across app restarts.

## ADR-002: AIProvider Abstraction & Dependency Injection in FastAPI (Lab 5, Variant B)
- **Context:** The initial ackend/main.py mixed HTTP routing, prompt formatting, .env reading, google.genai.Client instantiation, and HTTPException handling.
- **Decision:** Isolated the external AI SDK behind AIProvider (Protocol) in infrastructure/providers.py, moved business logic into AssistantService, and wired dependencies via FastAPI Depends.
- **Consequences:** Business logic and HTTP endpoints are tested in ~1.5s via MockAIProvider without API quota usage, and FallbackAIProvider was added without modifying service or router code.
