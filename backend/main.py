import os
import time
from typing import Literal
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from dotenv import load_dotenv
from google import genai

load_dotenv()

app = FastAPI(title="StudentTasker AI API", version="1.1.0")

class AskRequest(BaseModel):
    prompt: str = Field(..., min_length=2, max_length=1000)
    mode: Literal["short", "detailed"] = "detailed"

class AskResponse(BaseModel):
    answer: str
    processing_time_sec: float
    mode: str

@app.get("/health")
def health_check():
    return {"status": "ok"}

@app.post("/ask-gemini", response_model=AskResponse)
def ask_gemini(request: AskRequest):
    clean_prompt = request.prompt.strip()
    if len(clean_prompt) < 2:
        raise HTTPException(status_code=400, detail="Запит занадто короткий.")

    api_key = os.getenv("GEMINI_API_KEY")
    if not api_key:
        raise HTTPException(status_code=500, detail="GEMINI_API_KEY не налаштовано на сервері.")

    if request.mode == "short":
        style_instruction = (
            "Дай максимально стислу, чітку відповідь українською мовою: "
            "лише головна суть у 3–5 коротких пунктах або до 4 речень без зайвих вступів."
        )
    else:
        style_instruction = (
            "Дай розгорнуту, структуровану покрокову відповідь українською мовою "
            "з поясненнями та прикладами."
        )

    full_prompt = (
        f"Ти освітній асистент StudentTasker для студента університету. "
        f"{style_instruction}\n\nЗапит студента: {clean_prompt}"
    )

    start_time = time.perf_counter()
    try:
        client = genai.Client(api_key=api_key)
        response = client.models.generate_content(
            model="gemini-3.5-flash-lite",
            contents=full_prompt,
        )
        answer_text = response.text or "Не вдалося сформувати відповідь."
    except Exception as e:
        raise HTTPException(status_code=502, detail=f"Помилка зовнішнього AI-сервісу: {str(e)}")

    elapsed = round(time.perf_counter() - start_time, 2)
    return AskResponse(answer=answer_text, processing_time_sec=elapsed, mode=request.mode)
