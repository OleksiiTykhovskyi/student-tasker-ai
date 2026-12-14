import os
import time
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from dotenv import load_dotenv
from google import genai

load_dotenv(override=True)
API_KEY = os.getenv("GEMINI_API_KEY")

app = FastAPI(title="StudentTasker AI Backend")

class AskRequest(BaseModel):
    prompt: str = Field(..., min_length=2, max_length=1000)

class AskResponse(BaseModel):
    answer: str
    processing_time_sec: float

@app.get("/health")
def health_check():
    return {"status": "ok", "service": "StudentTasker AI Backend"}

@app.post("/ask-gemini", response_model=AskResponse)
def ask_gemini(request: AskRequest):
    clean_prompt = request.prompt.strip()
    if not clean_prompt:
        raise HTTPException(status_code=400, detail="апит не може бути порожнім")

    if not API_KEY:
        raise HTTPException(status_code=500, detail="AI-сервіс не налаштований на сервері")

    start_time = time.time()
    try:
        client = genai.Client(api_key=API_KEY)
        system_instruction = (
            "Ти — корисний навчальний асистент у мобільному додатку StudentTasker. "
            "ідповідай українською мовою чітко, структуровано (списком кроків) і по суті."
        )
        response = client.models.generate_content(
            model="gemini-3.5-flash-lite",
            contents=f"{system_instruction}\n\nапит студента: {clean_prompt}",
        )
        
        if not response.text:
            raise HTTPException(status_code=502, detail="AI повернув порожню відповідь")

        elapsed = round(time.time() - start_time, 2)
        return AskResponse(answer=response.text, processing_time_sec=elapsed)

    except HTTPException:
        raise
    except Exception as e:
        print("GEMINI ERROR:", repr(e))
        raise HTTPException(status_code=502, detail="омилка при зверненні до AI-сервісу.")
