import time
from domain.errors import ValidationError
from domain.interfaces import AIProvider
from domain.models import AskCommand, AssistantReply, ResponseMode


class AssistantService:
    """рикладний сервіс обробки навчальних запитів студента."""

    def __init__(self, ai_provider: AIProvider):
        self._ai_provider = ai_provider

    def build_prompt(self, clean_prompt: str, mode: ResponseMode) -> str:
        if mode == "short":
            style_instruction = (
                "ай максимально стислу, чітку відповідь українською мовою: "
                "лише головна суть у 3–5 коротких пунктах або до 4 речень без зайвих вступів."
            )
        else:
            style_instruction = (
                "ай розгорнуту, структуровану покрокову відповідь українською мовою "
                "з поясненнями та прикладами."
            )
        return (
            f"Ти освітній асистент StudentTasker для студента університету. "
            f"{style_instruction}\n\nапит студента: {clean_prompt}"
        )

    def ask(self, command: AskCommand) -> AssistantReply:
        clean_prompt = command.prompt.strip()
        if len(clean_prompt) < 2:
            raise ValidationError("апит занадто короткий.")

        full_prompt = self.build_prompt(clean_prompt=clean_prompt, mode=command.mode)
        start_time = time.perf_counter()
        answer_text = self._ai_provider.generate(full_prompt)
        elapsed = round(time.perf_counter() - start_time, 2)

        return AssistantReply(
            answer=answer_text,
            processing_time_sec=elapsed,
            mode=command.mode,
            provider_used=self._ai_provider.name,
        )