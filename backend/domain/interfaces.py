from typing import Protocol


class AIProvider(Protocol):
    """онтракт зовнішнього постачальника AI-генерації."""

    @property
    def name(self) -> str:
        ...

    def generate(self, full_prompt: str) -> str:
        ...