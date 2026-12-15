# Архітектурні рішення (ADR)

## ADR-001: Локальне сховище Jetpack Room у Mobile (Лаба №4)
Для збереження історії запитів на пристрої обрано Jetpack Room (SQLite) замість тимчасового списку в пам'яті.

## ADR-002: Виділення AIProvider за Protocol та Dependency Injection у FastAPI (Лаба №5, Варіант Б)
- **Проблема:** монолітний `backend/main.py` поєднував HTTP-роутинг, формування промпту, зчитування `.env`, виклик `google.genai.Client` та обробку помилок.
- **Рішення:** зовнішній AI SDK ізольовано за контрактом `AIProvider` (`Protocol`) у `infrastructure/providers.py`, прикладну логіку перенесено в `AssistantService`, а зв'язування реалізовано через `FastAPI Depends`.
- **Наслідки:** бізнес-логіка та HTTP-шар тестуються за ~1.5 с через `MockAIProvider` без витрати токенів API; додано `FallbackAIProvider` без зміни коду сервісу чи роутера.
