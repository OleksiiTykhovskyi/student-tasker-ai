from dataclasses import dataclass
from typing import Literal

ResponseMode = Literal["short", "detailed"]


@dataclass(frozen=True)
class AskCommand:
    prompt: str
    mode: ResponseMode = "detailed"


@dataclass(frozen=True)
class AssistantReply:
    answer: str
    processing_time_sec: float
    mode: ResponseMode
    provider_used: str = "real"