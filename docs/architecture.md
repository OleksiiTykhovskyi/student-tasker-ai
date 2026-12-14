# Архітектура системи (Architecture)

## омпоненти системи
1. Mobile Client (mobile/):
   - ова та UI: Kotlin, Jetpack Compose (ChatWithGeminiScreen у MainActivity.kt).
   - ережевий шар: Retrofit 2 + GsonConverterFactory + Kotlin Coroutines (StudentTaskerApi, RetrofitClient).
   - онфігурація мережі: дозвіл INTERNET та usesCleartextTraffic="true" в AndroidManifest.xml; базова адреса http://127.0.0.1:8000/.
2. Backend Server (backend/):
   - реймворк: Python, FastAPI, Uvicorn (backend/main.py).
   - Валідація: Pydantic-моделі AskRequest та AskResponse.
3. AI Component:
   - Провайдер: Google Gemini API через офіційний SDK google-genai.
   - одель: gemini-3.5-flash-lite.

## Потік даних (Data Flow)
ористувач (ввід тексту) -> Jetpack Compose UI (вВалідація) -> Retrofit POST /ask-gemini (JSON) -> FastAPI + Pydantic -> Google Gemini API -> FastAPI (формування JSON з часом обробки) -> Retrofit (парсинг AskResponse) -> Відображення картки вВідповіді в UI.