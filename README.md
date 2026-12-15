# StudentTasker AI

Mobile Android app (Kotlin, Jetpack Compose, Room) with a layered FastAPI backend and Google Gemini API integration for study explanations and task planning.

## Selected Variant & Scenario (Lab 5)
- **Variant:** Variant B — **FastAPI Backend Architecture** (ackend/).
- **Refactored End-to-End Scenario:** handling a student study request (POST /ask-gemini) with response mode selection (short / detailed) and local persistence in Android Room.
- **Post-Refactoring Extension:** FallbackAIProvider — a resilient wrapper around AIProvider that catches AIProviderError and returns a controlled fallback response when the primary AI provider fails.

## Project Structure
- ackend/ — Layered FastAPI backend:
  - core/config.py — centralized configuration (Settings, provider_mode, enable_fallback, 	imeout_sec);
  - domain/ — framework-independent models (AskCommand, AssistantReply), typed errors (DomainError, ValidationError, ConfigurationError, AIProviderError), and AIProvider (Protocol);
  - infrastructure/providers.py — interchangeable RealGeminiProvider, MockAIProvider, and FallbackAIProvider;
  - services/assistant_service.py — application service (AssistantService) handling validation and prompt building;
  - pi/ — Pydantic schemas (schemas.py), FastAPI Depends DI (dependencies.py), centralized exception handlers (error_handlers.py), and HTTP routes (
outes.py);
  - 	ests/test_assistant.py — 6 automated unit and integration tests using pytest without external network calls.
- mobile/ — Android client (Jetpack Compose + Retrofit + Jetpack Room SQLite).
- docs/ — Knowledge Base (rchitecture.md, 	esting.md, decisions.md, known-limitations.md).

## Run & Test Commands

### 1. Start FastAPI Backend
\\ash
cd backend
pip install -r requirements.txt
uvicorn main:app --reload
\
### 2. Run Automated Tests (Offline, No Real Gemini API)
\\ash
cd backend
python -m pytest -v
\
### 3. Connect Android Emulator
\\ash
adb reverse tcp:8000 tcp:8000
\