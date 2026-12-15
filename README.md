# StudentTasker AI

Мобільний застосунок на Android (Kotlin, Jetpack Compose, Room) з FastAPI backend та інтеграцією Google Gemini API для пояснення навчальних тем і планування підготовки до занять.

## Архітектурний варіант (Лабораторна робота №5)
- **Обраний варіант:** Варіант Б — **FastAPI Backend Architecture** (`backend/`).
- **Обраний наскрізний сценарій:** обробка навчального запиту студента (`POST /ask-gemini`) з вибором режиму відповіді (`short` / `detailed`) та відображенням і локальним збереженням результату в Android-клієнті.
- **Контрольне розширення після рефакторингу:** `FallbackAIProvider` — резервний провайдер, який перехоплює `AIProviderError` при збої основного AI-сервісу та повертає контрольовану резервну відповідь.

## Структура проєкту
- `backend/` — FastAPI backend із шаруватою архітектурою:
  - `core/config.py` — централізована конфігурація (`Settings`, вибір режиму `real` / `mock`, `enable_fallback`);
  - `domain/` — доменні моделі (`AskCommand`, `AssistantReply`), типізовані помилки (`DomainError`, `ValidationError`, `ConfigurationError`, `AIProviderError`) та контракт `AIProvider` (`Protocol`);
  - `infrastructure/providers.py` — взаємозамінні реалізації `RealGeminiProvider`, `MockAIProvider` та `FallbackAIProvider`;
  - `services/assistant_service.py` — прикладна бізнес-логіка формування промпту та обробки запиту;
  - `api/` — Pydantic-схеми (`schemas.py`), DI через `Depends` (`dependencies.py`), централізований обробник помилок (`error_handlers.py`) та маршрути (`routes.py`);
  - `tests/test_assistant.py` — 6 автоматизованих unit- та інтеграційних тестів на `pytest` без реального зовнішнього API.
- `mobile/` — Android-застосунок (Jetpack Compose + Retrofit + Jetpack Room SQLite).
- `docs/` — база знань проєкту (архітектура, тестування, архітектурні рішення, відомі обмеження).

## Команди запуску та тестування

### 1. Запуск backend (FastAPI)
```bash
cd backend
pip install -r requirements.txt
uvicorn main:app --reload
```

### 2. Запуск автоматизованих тестів (без реального Gemini API)
```bash
cd backend
python -m pytest -v
```

### 3. Підключення Android-емулятора
```bash
adb reverse tcp:8000 tcp:8000
```
