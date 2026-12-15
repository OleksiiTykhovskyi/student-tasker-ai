from typing import Literal, Optional
from pydantic import BaseModel, Field

ResponseMode = Literal["short", "detailed"]
ContextStatus = Literal["not_provided", "used", "not_found_in_context"]


class AskRequest(BaseModel):
    prompt: str = Field(..., min_length=1, max_length=2000, description="Навчальний запит студента")
    mode: ResponseMode = Field(default="short", description="Режим відповіді: short або detailed")
    context_material: Optional[str] = Field(
        default=None,
        max_length=6000,
        description="Власний навчальний матеріал (конспект/нотатки)",
    )


class AskResponse(BaseModel):
    answer: str
    mode: ResponseMode
    response_time_sec: float
    provider: str
    used_context: bool = False
    context_status: ContextStatus = "not_provided"


class ErrorResponse(BaseModel):
    detail: str
    error_code: str


class HealthResponse(BaseModel):
    status: str
    provider: str
