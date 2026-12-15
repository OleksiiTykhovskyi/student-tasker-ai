import os
from dataclasses import dataclass
from dotenv import load_dotenv

load_dotenv()


@dataclass(frozen=True)
class Settings:
    app_title: str = "StudentTasker AI API"
    app_version: str = "2.0.0"
    gemini_api_key: str = os.getenv("GEMINI_API_KEY", "").strip()
    gemini_model: str = os.getenv("GEMINI_MODEL", "gemini-3.5-flash-lite").strip()
    provider_mode: str = os.getenv("AI_PROVIDER_MODE", "real").strip().lower()
    timeout_sec: float = float(os.getenv("AI_TIMEOUT_SEC", "15.0"))
    enable_fallback: bool = os.getenv("AI_ENABLE_FALLBACK", "false").strip().lower() == "true"


def get_settings() -> Settings:
    return Settings()