from fastapi import FastAPI
from api.error_handlers import register_error_handlers
from api.routes import router
from core.config import get_settings

settings = get_settings()
app = FastAPI(title=settings.app_title, version=settings.app_version)

register_error_handlers(app)
app.include_router(router)