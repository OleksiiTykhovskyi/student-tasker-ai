from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse
from domain.errors import (
    AIProviderError,
    ConfigurationError,
    DomainError,
    ValidationError,
)


def register_error_handlers(app: FastAPI) -> None:
    @app.exception_handler(DomainError)
    async def domain_error_handler(_: Request, exc: DomainError) -> JSONResponse:
        if isinstance(exc, ValidationError):
            status_code = 400
        elif isinstance(exc, ConfigurationError):
            status_code = 500
        elif isinstance(exc, AIProviderError):
            status_code = 502
        else:
            status_code = 400

        return JSONResponse(
            status_code=status_code,
            content={"detail": exc.message, "error_code": exc.code},
        )