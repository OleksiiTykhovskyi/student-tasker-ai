import pytest
from fastapi.testclient import TestClient
from api.dependencies import get_assistant_service
from domain.errors import AIProviderError, ValidationError
from domain.models import AskCommand
from infrastructure.providers import FallbackAIProvider, MockAIProvider
from main import app
from services.assistant_service import NOT_FOUND_MARKER, AssistantService


class FailingAIProvider:
    @property
    def name(self) -> str:
        return "failing-provider"

    def generate(self, prompt: str) -> str:
        raise AIProviderError("Simulated Gemini outage")


class NotFoundContextMockProvider:
    @property
    def name(self) -> str:
        return "not-found-mock"

    def generate(self, prompt: str) -> str:
        return f"{NOT_FOUND_MARKER} Not in text."


def test_1_service_uses_mock_provider_and_builds_short_prompt():
    mock = MockAIProvider(canned_response="Short reply about REST API.")
    service = AssistantService(provider=mock)
    reply = service.ask(AskCommand(prompt="What is REST API?", mode="short"))
    assert reply.answer == "Short reply about REST API."
    assert reply.used_context is False
    assert reply.context_status == "not_provided"


def test_2_service_builds_detailed_prompt_for_detailed_mode():
    mock = MockAIProvider(canned_response="Detailed explanation.")
    service = AssistantService(provider=mock)
    reply = service.ask(AskCommand(prompt="Explain MVVM", mode="detailed"))
    assert reply.mode == "detailed"
    assert mock.last_received_prompt is not None


def test_3_service_raises_domain_validation_error_for_whitespace_prompt():
    mock = MockAIProvider()
    service = AssistantService(provider=mock)
    with pytest.raises(ValidationError):
        service.ask(AskCommand(prompt="   ", mode="short"))
    assert mock.last_received_prompt is None


def test_4_service_propagates_controlled_ai_provider_error():
    service = AssistantService(provider=FailingAIProvider())
    with pytest.raises(AIProviderError):
        service.ask(AskCommand(prompt="Test error", mode="short"))


def test_5_fallback_provider_recovers_when_primary_provider_fails():
    backup = MockAIProvider(canned_response="Fallback reply.")
    fallback = FallbackAIProvider(primary=FailingAIProvider(), backup=backup)
    service = AssistantService(provider=fallback)
    reply = service.ask(AskCommand(prompt="What is Docker?", mode="short"))
    assert reply.answer == "Fallback reply."


def test_6_http_endpoint_works_via_di_override_without_real_network():
    mock = MockAIProvider(canned_response="Reply via DI.")
    app.dependency_overrides[get_assistant_service] = lambda: AssistantService(provider=mock)
    try:
        client = TestClient(app)
        res = client.post("/ask-gemini", json={"prompt": "What is DI?", "mode": "short"})
        assert res.status_code == 200
        data = res.json()
        assert data["answer"] == "Reply via DI."
        assert data["used_context"] is False
    finally:
        app.dependency_overrides.clear()


def test_7_service_uses_custom_context_material_when_provided():
    mock = MockAIProvider(canned_response="Deadline is Friday 18:00.")
    service = AssistantService(provider=mock)
    reply = service.ask(
        AskCommand(
            prompt="When is deadline?",
            mode="short",
            context_material="Course rules: lab deadline is Friday 18:00.",
        )
    )
    assert "=== НАВЧАЛЬНИЙ МАТЕРІАЛ ===" in mock.last_received_prompt
    assert reply.used_context is True
    assert reply.context_status == "used"


def test_8_service_handles_not_found_in_context_gracefully():
    service = AssistantService(provider=NotFoundContextMockProvider())
    reply = service.ask(
        AskCommand(
            prompt="Capital of France?",
            mode="short",
            context_material="Networking notes: TCP guarantees reliable delivery.",
        )
    )
    assert reply.used_context is False
    assert reply.context_status == "not_found_in_context"


def test_9_service_rejects_too_long_context_material():
    service = AssistantService(provider=MockAIProvider())
    with pytest.raises(ValidationError):
        service.ask(
            AskCommand(
                prompt="Summarize",
                mode="short",
                context_material="A" * 6005,
            )
        )
