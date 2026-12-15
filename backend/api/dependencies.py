from fastapi import Depends
from core.config import Settings, get_settings
from domain.interfaces import AIProvider
from infrastructure.providers import (
    FallbackAIProvider,
    MockAIProvider,
    RealGeminiProvider,
)
from services.assistant_service import AssistantService


def get_ai_provider(settings: Settings = Depends(get_settings)) -> AIProvider:
    if settings.provider_mode == "mock":
        primary: AIProvider = MockAIProvider(
            canned_response="емонстраційна відповідь від MockAIProvider (режим без зовнішнього API)."
        )
    else:
        primary = RealGeminiProvider(
            api_key=settings.gemini_api_key,
            model=settings.gemini_model,
        )

    if settings.enable_fallback:
        backup = MockAIProvider(
            canned_response=(
                "сновний AI-сервіс тимчасово недоступний. "
                "Сформовано резервну відповідь через FallbackAIProvider."
            )
        )
        return FallbackAIProvider(primary=primary, backup=backup)

    return primary


def get_assistant_service(
    provider: AIProvider = Depends(get_ai_provider),
) -> AssistantService:
    return AssistantService(ai_provider=provider)