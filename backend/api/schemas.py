from typing import Literal
from pydantic import BaseModel, Field


class AskRequest(BaseModel):
    prompt: str = Field(..., min_length=2, max_length=1000)
    mode: Literal["short", "detailed"] = "detailed"


class AskResponse(BaseModel):
    answer: str
    processing_time_sec: float
    mode: str


class HealthResponse(BaseModel):
    status: str
    provider: str
    fallback_enabled: bool