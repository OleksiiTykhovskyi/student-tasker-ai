import time
from typing import Optional, Tuple
from domain.errors import ValidationError
from domain.interfaces import AIProvider
from domain.models import AskCommand, AssistantReply, ContextStatus

MAX_CONTEXT_LENGTH = 6000
NOT_FOUND_MARKER = "[NO_ANSWER_IN_CONTEXT]"


class AssistantService:
    def __init__(self, provider: AIProvider = None, ai_provider: AIProvider = None) -> None:
        self._provider = provider or ai_provider

    def prepare_input(self, command: AskCommand) -> Tuple[str, Optional[str]]:
        cleaned_prompt = command.prompt.strip()
        if not cleaned_prompt:
            raise ValidationError("Запит не може бути порожнім.")
        cleaned_context: Optional[str] = None
        if command.context_material is not None:
            stripped_ctx = command.context_material.strip()
            if stripped_ctx:
                if len(stripped_ctx) > MAX_CONTEXT_LENGTH:
                    raise ValidationError(f"Обсяг власного матеріалу перевищує {MAX_CONTEXT_LENGTH} символів.")
                cleaned_context = stripped_ctx
        return cleaned_prompt, cleaned_context

    def build_prompt(self, prompt: str, mode: str, context_material: Optional[str]) -> str:
        if mode == "short":
            style_instruction = "Дай коротку, чітку та структуровану відповідь українською мовою (3-5 речень або короткий список ключових тез)."
        else:
            style_instruction = "Дай детальне, структуроване пояснення українською мовою з прикладами, ключовими термінами та покроковим розбором."
        if context_material:
            parts = [
                style_instruction,
                f"ІНСТРУКЦІЯ: Дай відповідь на запитання студента, спираючись на факти з наведеного нижче навчального матеріалу (не вигадуй сторонніх фактів). Якщо інформації за темою запитання в тексті взагалі немає, поверни лише {NOT_FOUND_MARKER}.",
                "",
                "=== НАВЧАЛЬНИЙ МАТЕРІАЛ ===",
                context_material,
                "=== КІНЕЦЬ МАТЕРІАЛУ ===",
                "",
                f"Запит студента: {prompt}",
            ]
            return chr(10).join(parts)
        return chr(10).join([style_instruction, "", f"Запит студента: {prompt}"])

    def process_result(self, raw_answer: str, has_context: bool) -> Tuple[str, bool, ContextStatus]:
        cleaned_answer = raw_answer.strip()
        if not has_context:
            return cleaned_answer, False, "not_provided"
        if NOT_FOUND_MARKER in cleaned_answer:
            return (
                "У наданому навчальному матеріалі не знайдено інформації для відповіді на це запитання. Спробуйте доповнити конспект або надішліть запит без прив'язки до матеріалу.",
                False,
                "not_found_in_context",
            )
        return cleaned_answer, True, "used"

    def ask(self, command: AskCommand) -> AssistantReply:
        cleaned_prompt, cleaned_context = self.prepare_input(command)
        full_prompt = self.build_prompt(cleaned_prompt, command.mode, cleaned_context)
        start_time = time.perf_counter()
        raw_answer = self._provider.generate(full_prompt)
        elapsed_sec = round(time.perf_counter() - start_time, 2)
        final_answer, used_context, context_status = self.process_result(raw_answer, has_context=bool(cleaned_context))
        return AssistantReply(
            answer=final_answer,
            mode=command.mode,
            response_time_sec=elapsed_sec,
            provider=self._provider.name,
            used_context=used_context,
            context_status=context_status,
        )
