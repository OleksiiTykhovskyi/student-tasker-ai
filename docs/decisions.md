# рхітектурні рішення (ADR)

## ADR-001: окальне сховище Jetpack Room у Mobile (аба 4)
ля збереження історії запитів на пристрої обрано Jetpack Room (SQLite) замість тимчасового списку в пам'яті.

## ADR-002: иділення AIProvider за Protocol та Dependency Injection у FastAPI (аба 5, аріант )
- **роблема:** монолітний `backend/main.py` поєднував HTTP-роутинг, формування промпту, зчитування `.env`, виклик `google.genai.Client` та обробку помилок.
- **ішення:** зовнішній AI SDK ізольовано за контрактом `AIProvider` (`Protocol`) у `infrastructure/providers.py`, прикладну логіку перенесено в `AssistantService`, а зв'язування реалізовано через `FastAPI Depends`.
- **аслідки:** бізнес-логіка та HTTP-шар тестуються за ~1.5 с через `MockAIProvider` без витрати токенів API; додано `FallbackAIProvider` без зміни коду сервісу чи роутера.
