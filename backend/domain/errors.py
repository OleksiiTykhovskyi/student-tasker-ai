class DomainError(Exception):
    """азова помилка прикладної логіки."""

    def __init__(self, message: str, code: str = "DOMAIN_ERROR"):
        self.message = message
        self.code = code
        super().__init__(message)


class ValidationError(DomainError):
    """екоректні вхідні дані користувача."""

    def __init__(self, message: str):
        super().__init__(message, code="VALIDATION_ERROR")


class ConfigurationError(DomainError):
    """ідсутня або некоректна конфігурація сервера."""

    def __init__(self, message: str):
        super().__init__(message, code="CONFIGURATION_ERROR")


class AIProviderError(DomainError):
    """омилка взаємодії із зовнішнім AI-провайдером."""

    def __init__(self, message: str):
        super().__init__(message, code="AI_PROVIDER_ERROR")