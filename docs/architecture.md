# Архітектура системи (Architecture)

## Компоненти системи
1. Mobile Client (mobile/):
   - Мова та UI: Kotlin, Jetpack Compose (ChatWithGeminiScreen у MainActivity.kt).
   - Мережевий шар: Retrofit 2 + GsonConverterFactory + Kotlin Coroutines (StudentTaskerApi, RetrofitClient).
   - Конфігурація мережі: дозвіл INTERNET та usesCleartextTraffic="true" в AndroidManifest.xml; базова адреса http://127.0.0.1:8000/.
2. Backend Server (backend/):
   - Фреймворк: Python, FastAPI, Uvicorn (backend/main.py).
   - Валідація: Pydantic-моделі AskRequest та AskResponse.
3. AI Component:
   - Провайдер: Google Gemini API через офіційний SDK google-genai.
   - Модель: gemini-3.5-flash-lite.

## Потік даних (Data Flow)
Користувач (ввід тексту + вибір режиму) -> Jetpack Compose UI (валідація) -> Retrofit POST /ask-gemini (JSON) -> FastAPI + Pydantic -> Google Gemini API -> FastAPI (формування JSON з часом обробки) -> Retrofit (парсинг AskResponse) -> Відображення картки відповіді в UI.
