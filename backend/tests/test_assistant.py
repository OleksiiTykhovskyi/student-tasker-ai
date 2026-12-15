from fastapi.testclient import TestClient
import pytest

from api.dependencies import get_assistant_service
from domain.errors import AIProviderError, ValidationError
from domain.models import AskCommand
from infrastructure.providers import FallbackAIProvider, MockAIProvider
from main import app
from services.assistant_service import AssistantService


def test_1_service_uses_mock_provider_and_builds_short_prompt():
    mock_provider = MockAIProvider(canned_response="1. ункт \n2. ункт ")
    service = AssistantService(ai_provider=mock_provider)

    reply = service.ask(AskCommand(prompt="  Що таке DI?  ", mode="short"))

    assert reply.answer == "1. ункт \n2. ункт "
    assert reply.mode == "short"
    assert reply.provider_used == "mock_ai"
    assert mock_provider.last_received_prompt is not None
    assert "максимально стислу" in mock_provider.last_received_prompt
    assert "Що таке DI?" in mock_provider.last_received_prompt


def test_2_service_builds_detailed_prompt_for_detailed_mode():
    mock_provider = MockAIProvider(canned_response="етальне пояснення.")
    service = AssistantService(ai_provider=mock_provider)

    reply = service.ask(AskCommand(prompt="оясни патерн Repository", mode="detailed"))

    assert reply.mode == "detailed"
    assert mock_provider.last_received_prompt is not None
    assert "розгорнуту, структуровану" in mock_provider.last_received_prompt


def test_3_service_raises_domain_validation_error_for_whitespace_prompt():
    mock_provider = MockAIProvider()
    service = AssistantService(ai_provider=mock_provider)

    with pytest.raises(ValidationError) as exc_info:
        service.ask(AskCommand(prompt="   ", mode="short"))

    assert exc_info.value.code == "VALIDATION_ERROR"
    assert mock_provider.last_received_prompt is None


def test_4_service_propagates_controlled_ai_provider_error():
    failing_provider = MockAIProvider(should_fail=True)
    service = AssistantService(ai_provider=failing_provider)

    with pytest.raises(AIProviderError) as exc_info:
        service.ask(AskCommand(prompt="Як працює FastAPI?", mode="short"))

    assert exc_info.value.code == "AI_PROVIDER_ERROR"


def test_5_fallback_provider_recovers_when_primary_provider_fails():
    failing_primary = MockAIProvider(should_fail=True)
    backup_provider = MockAIProvider(canned_response="езервна відповідь із кешу/fallback.")
    fallback_provider = FallbackAIProvider(primary=failing_primary, backup=backup_provider)
    service = AssistantService(ai_provider=fallback_provider)

    reply = service.ask(AskCommand(prompt="Що таке REST?", mode="short"))

    assert reply.answer == "езервна відповідь із кешу/fallback."
    assert reply.provider_used == "fallback->mock_ai"


def test_6_http_endpoint_works_via_di_override_without_real_network():
    def override_service() -> AssistantService:
        return AssistantService(
            ai_provider=MockAIProvider(canned_response="HTTP відповідь без реального Gemini API")
        )

    app.dependency_overrides[get_assistant_service] = override_service
    client = TestClient(app)

    response = client.post(
        "/ask-gemini",
        json={"prompt": "еревірка інтеграції FastAPI", "mode": "short"},
    )
    app.dependency_overrides.clear()

    assert response.status_code == 200
    data = response.json()
    assert data["answer"] == "HTTP відповідь без реального Gemini API"
    assert data["mode"] == "short"
    assert "processing_time_sec" in data