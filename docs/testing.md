# Testing Strategy (StudentTasker AI)

## Automated Backend Tests (Lab 5)
Located in ackend/tests/test_assistant.py and executed via python -m pytest -v with zero network calls:
1. 	est_1_service_uses_mock_provider_and_builds_short_prompt — verifies MockAIProvider injection and prompt formatting for short mode.
2. 	est_2_service_builds_detailed_prompt_for_detailed_mode — verifies prompt formatting for detailed mode.
3. 	est_3_service_raises_domain_validation_error_for_whitespace_prompt — verifies ValidationError is raised on whitespace-only input without calling the provider.
4. 	est_4_service_propagates_controlled_ai_provider_error — verifies controlled propagation of AIProviderError on provider failure.
5. 	est_5_fallback_provider_recovers_when_primary_provider_fails — verifies FallbackAIProvider recovery when the primary provider fails.
6. 	est_6_http_endpoint_works_via_di_override_without_real_network — verifies POST /ask-gemini via TestClient and pp.dependency_overrides.

## End-to-End Emulator Verification
- Success path (mobile -> FastAPI -> RealGeminiProvider) returns a formatted answer and persists the record in Room.
- Failure path (stopped backend or invalid input) displays a controlled UI error state without corrupting local Room history.
