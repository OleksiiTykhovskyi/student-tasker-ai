# System Architecture (StudentTasker AI)

## High-Level Flow
\\	ext
Android UI (Jetpack Compose)
   |-- Local Storage: Jetpack Room (HistoryDatabase.kt -> SQLite)
   +-- Remote API: Retrofit -> FastAPI Router (api/routes.py)
                                    | (Depends DI)
                                    v
                             AssistantService (services/assistant_service.py)
                                    | (Protocol AIProvider)
                                    v
                     +--------------+--------------+
                     v                             v
           RealGeminiProvider             MockAIProvider
          (Google Gemini SDK)          (Offline / Unit Tests)
                     ^
                     | (post-refactoring extension wrapper)
             FallbackAIProvider
\
## Backend Layer Responsibilities (Variant B)
1. **API Layer (pi/):** receives HTTP requests (
outes.py), validates payloads with Pydantic (schemas.py), wires dependencies via Depends (dependencies.py), and maps domain errors to HTTP status codes (error_handlers.py).
2. **Application Service (services/assistant_service.py):** encapsulates the use case — input trimming, prompt construction for short and detailed modes, calling AIProvider, and timing execution.
3. **Domain Layer (domain/):** defines framework-agnostic models (AskCommand, AssistantReply), the AIProvider Protocol, and typed errors (ValidationError, ConfigurationError, AIProviderError).
4. **Infrastructure Layer (infrastructure/providers.py):** isolates Google Gemini SDK (RealGeminiProvider), provides offline deterministic behavior (MockAIProvider), and adds resilient recovery (FallbackAIProvider).
5. **Core Configuration (core/config.py):** centralizes environment settings (GEMINI_API_KEY, GEMINI_MODEL, AI_PROVIDER_MODE, AI_ENABLE_FALLBACK).
