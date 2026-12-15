# Тестування StudentTasker AI

## Автоматизовані тести (`backend/tests/test_assistant.py`)
Запуск: `cd backend && python -m pytest -v` (9/9 passed):
1. `test_1_service_uses_mock_provider_and_builds_short_prompt` — перевірка короткого режиму.
2. `test_2_service_builds_detailed_prompt_for_detailed_mode` — перевірка детального режиму.
3. `test_3_service_raises_domain_validation_error_for_whitespace_prompt` — валідація порожнього запиту.
4. `test_4_service_propagates_controlled_ai_error` — обробка помилки AI-провайдера.
5. `test_5_fallback_provider_recovers_when_primary_provider_fails` — перевірка резервного `FallbackAIProvider`.
6. `test_6_http_endpoint_works_via_di_override_without_real_network` — інтеграційний HTTP-тест `/ask-gemini`.
7. `test_7_service_uses_custom_context_material_when_provided` — перевірка формування промпту з власним конспектом та статусу `used`.
8. `test_8_service_handles_not_found_in_context_gracefully` — обробка відсутності відповіді в конспекті (`not_found_in_context`).
9. `test_9_service_rejects_too_long_context_material` — валідація перевищення ліміту 6000 символів.
