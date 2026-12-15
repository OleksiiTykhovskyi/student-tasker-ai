from fastapi import APIRouter, Depends
from api.dependencies import get_ai_provider, get_assistant_service
from api.schemas import AskRequest, AskResponse, HealthResponse
from domain.interfaces import AIProvider
from domain.models import AskCommand
from services.assistant_service import AssistantService

router = APIRouter()


@router.get("/health", response_model=HealthResponse)
def health_check(provider: AIProvider = Depends(get_ai_provider)) -> HealthResponse:
    return HealthResponse(status="ok", provider=provider.name)


@router.post("/ask-gemini", response_model=AskResponse)
def ask_gemini(
    payload: AskRequest,
    service: AssistantService = Depends(get_assistant_service),
) -> AskResponse:
    command = AskCommand(
        prompt=payload.prompt,
        mode=payload.mode,
        context_material=payload.context_material,
    )
    reply = service.ask(command)
    return AskResponse(
        answer=reply.answer,
        mode=reply.mode,
        response_time_sec=reply.response_time_sec,
        provider=reply.provider,
        used_context=reply.used_context,
        context_status=reply.context_status,
    )
