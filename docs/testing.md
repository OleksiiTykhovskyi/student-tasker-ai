# Тестування (StudentTasker AI)

## Автоматизовані тести Backend (Лабораторна робота №5)
Тести розташовані у `backend/tests/test_assistant.py` та запускаються командою `python -m pytest -v` без мережевих викликів до Google Gemini API:
1. `test_1_service_uses_mock_provider_and_builds_short_prompt` — перевірка ін'єкції `MockAIProvider` у `AssistantService` та генерації промпту для режиму `short`.
2. `test_2_service_builds_detailed_prompt_for_detailed_mode` — перевірка побудови розгорнутого промпту для режиму `detailed`.
3. `test_3_service_raises_domain_validation_error_for_whitespace_prompt` — перевірка генерації доменної помилки `ValidationError` для пробільного рядка без виклику AI-провайдера.
4. `test_4_service_propagates_controlled_ai_provider_error` — перевірка контрольованого прокидання `AIProviderError` при збої провайдера.
5. `test_5_fallback_provider_recovers_when_primary_provider_fails` — перевірка контрольного розширення `FallbackAIProvider` при відмові основного провайдера.
6. `test_6_http_endpoint_works_via_di_override_without_real_network` — перевірка HTTP-ендпоїнту `POST /ask-gemini` через `TestClient` і перевизначення залежності `app.dependency_overrides`.

## Перевірка наскрізного сценарію на емуляторі
- Успішний запит (`mobile -> FastAPI -> RealGeminiProvider`) повертає відповідь у заданому режимі та зберігає запис у локальну БД Room.
- При недоступності backend або некоректному вводі клієнт відображає контрольоване повідомлення про помилку без збереження невалідного запису в локальну історію.
