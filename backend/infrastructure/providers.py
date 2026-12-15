from google import genai
from domain.errors import AIProviderError, ConfigurationError
from domain.interfaces import AIProvider


class RealGeminiProvider:
    """еальна інтеграція з Google Gemini SDK."""

    def __init__(self, api_key: str, model: str = "gemini-3.5-flash-lite"):
        self._api_key = api_key
        self._model = model

    @property
    def name(self) -> str:
        return "real_gemini"

    def generate(self, full_prompt: str) -> str:
        if not self._api_key:
            raise ConfigurationError("GEMINI_API_KEY не налаштовано на сервері.")
        try:
            client = genai.Client(api_key=self._api_key)
            response = client.models.generate_content(
                model=self._model,
                contents=full_prompt,
            )
            return response.text or "е вдалося сформувати відповідь."
        except ConfigurationError:
            raise
        except Exception as exc:
            raise AIProviderError(f"омилка зовнішнього AI-сервісу: {exc}") from exc


class MockAIProvider:
    """Тестова та офлайн-реалізація AIProvider без мережевих викликів."""

    def __init__(
        self,
        canned_response: str = "Тестова відповідь від MockAIProvider.",
        should_fail: bool = False,
    ):
        self._canned_response = canned_response
        self._should_fail = should_fail
        self.last_received_prompt: str | None = None

    @property
    def name(self) -> str:
        return "mock_ai"

    def generate(self, full_prompt: str) -> str:
        self.last_received_prompt = full_prompt
        if self._should_fail:
            raise AIProviderError("Симульований збій зовнішнього AI-провайдера.")
        return self._canned_response


class FallbackAIProvider:
    """
    онтрольне розширення після рефакторингу (аріант ):
    обгортає основний AIProvider і при його збої повертає безпечну резервну відповідь.
    """

    def __init__(self, primary: AIProvider, backup: AIProvider):
        self._primary = primary
        self._backup = backup
        self._last_provider_name = primary.name

    @property
    def name(self) -> str:
        return self._last_provider_name

    def generate(self, full_prompt: str) -> str:
        try:
            result = self._primary.generate(full_prompt)
            self._last_provider_name = self._primary.name
            return result
        except AIProviderError:
            self._last_provider_name = f"fallback->{self._backup.name}"
            return self._backup.generate(full_prompt)