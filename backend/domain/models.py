from dataclasses import dataclass
from typing import Literal, Optional

ResponseMode = Literal["short", "detailed"]
ContextStatus = Literal["not_provided", "used", "not_found_in_context"]


@dataclass(frozen=True)
class AskCommand:
    prompt: str
    mode: ResponseMode = "short"
    context_material: Optional[str] = None


@dataclass(frozen=True)
class AssistantReply:
    answer: str
    mode: ResponseMode
    response_time_sec: float
    provider: str
    used_context: bool = False
    context_status: ContextStatus = "not_provided"
