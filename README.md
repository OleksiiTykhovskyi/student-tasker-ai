# StudentTasker AI

Інтелектуальний мобільний асистент студента (FastAPI Backend + Android Jetpack Compose / Room), розроблений у межах циклу лабораторних робіт.

## Архітектура та функціональність

### Backend (`backend/`)
Побудований за принципами чистої багатошарової архітектури з інверсією залежностей (Dependency Injection):
- **`domain/`** — доменні моделі (`AskCommand`, `AssistantReply`), інтерфейс `AIProvider` та контрольовані винятки (`ValidationError`, `AIProviderError`, `ConfigurationError`).
- **`services/assistant_service.py`** — прикладна бізнес-логіка: валідація вхідних даних і довжини конспекту (до 6000 символів), побудова промпту для режимів `short` / `detailed` з опорою на власний навчальний матеріал, постобробка відповіді та маркера `[NO_ANSWER_IN_CONTEXT]`.
- **`infrastructure/providers.py`** — `RealGeminiProvider` (Google Gemini SDK), `MockAIProvider` та резервний `FallbackAIProvider`.
- **`api/`** — REST API (`POST /ask-gemini`, `GET /health`), Pydantic-схеми та DI-залежності.
- **`tests/test_assistant.py`** — 9 модульних та інтеграційних тестів на `pytest`.

### Mobile Client (`mobile/`)
- **UI (Jetpack Compose):** поле запиту, блок власного конспекту / нотаток із перемикачем режиму опори на матеріал, вибір режиму (`Коротко` / `Детально`), індикатор джерела відповіді та локальна історія.
- **Room Database (v2):** локальне збереження історії запитів, використаного контексту та статусу в `student_tasker_history.db`.

## Запуск проєкту

1. Backend: `cd backend && python -m pytest -v && uvicorn main:app --host 0.0.0.0 --port 8000`
2. Android: `adb reverse tcp:8000 tcp:8000` та запуск модуля `mobile` в Android Studio.
