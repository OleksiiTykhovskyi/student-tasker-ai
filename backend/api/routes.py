from fastapi import APIRouter, Depends
from api.dependencies import get_ai_provider, get_assistant_service
from api.schemas import AskRequest, AskResponse, HealthResponse
from core.config import Settings, get_settings
from domain.interfaces import AIProvider
from domain.models import AskCommand
from services.assistant_service import AssistantService

router = APIRouter()


@router.get("/health", response_model=HealthResponse)
def health_check(
    settings: Settings = Depends(get_settings),
    provider: AIProvider = Depends(get_ai_provider),
) -> HealthResponse:
    return HealthResponse(
        status="ok",
        provider=provider.name,
        fallback_enabled=settings.enable_fallback,
    )


@router.post("/ask-gemini", response_model=AskResponse)
def ask_gemini(
    request: AskRequest,
    service: AssistantService = Depends(get_assistant_service),
) -> AskResponse:
    reply = service.ask(AskCommand(prompt=request.prompt, mode=request.mode))
    return AskResponse(
        answer=reply.answer,
        processing_time_sec=reply.processing_time_sec,
        mode=reply.mode,
    )