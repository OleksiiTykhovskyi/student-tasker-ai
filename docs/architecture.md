# Архітектура системи (StudentTasker AI)

## Загальна схема взаємодії
```text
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
                     | (обгортка контрольного розширення)
             FallbackAIProvider
```

## Розподіл відповідальності в Backend (Варіант Б)
1. **API Layer (`api/`):** приймає HTTP-запити (`routes.py`), валідує JSON через Pydantic (`schemas.py`), впроваджує залежності через `Depends` (`dependencies.py`) та централізовано перетворює доменні винятки на HTTP-статуси (`error_handlers.py`).
2. **Application Service (`services/assistant_service.py`):** інкапсулює прикладний сценарій — очищення запиту, побудову системного промпту для режимів `short` і `detailed`, виклик абстракції `AIProvider` та вимірювання часу обробки.
3. **Domain Layer (`domain/`):** містить незалежні від фреймворку моделі (`AskCommand`, `AssistantReply`), інтерфейс `AIProvider` (`Protocol`) та типізовані помилки (`ValidationError`, `ConfigurationError`, `AIProviderError`).
4. **Infrastructure Layer (`infrastructure/providers.py`):** ізолює роботу із зовнішнім Google Gemini SDK (`RealGeminiProvider`), надає офлайн-реалізацію (`MockAIProvider`) та резервну обгортку (`FallbackAIProvider`).
5. **Core Configuration (`core/config.py`):** єдина точка зчитування змінних середовища (`GEMINI_API_KEY`, `GEMINI_MODEL`, `AI_PROVIDER_MODE`, `AI_ENABLE_FALLBACK`).
