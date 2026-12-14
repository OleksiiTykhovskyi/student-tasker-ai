# API онтракт (API Contract)

азова адреса локального сервера: http://127.0.0.1:8000

## 1. Перевірка стану сервера
- етод та шлях: GET /health
- спішна відповідь (200 OK):
{"status": "ok"}

## 2. апит до AI-асистента
- етод та шлях: POST /ask-gemini
- аголовки: Content-Type: application/json
- Тіло запиту (AskRequest):
{"prompt": "Склади план підготовки до іспиту з комп'ютерних мереж за 2 дні"}
  - prompt (string, обов'язкове): текст запиту (від 2 до 1000 символів).

- спішна відповідь (200 OK, AskResponse):
{"answer": "Привіт! Я твій асистент у StudentTasker...", "processing_time_sec": 4.98}
  - answer (string): згенерована відповідь.
  - processing_time_sec (float): час генерації в секундах.

## 3. оди помилок
- 400 Bad Request / 422 Unprocessable Entity - пПорожній або некоректний prompt.
- 500 Internal Server Error - відсутній або не налаштований GEMINI_API_KEY на сервері.
- 502 Bad Gateway - помилка під час звернення до зовнішнього Google Gemini API.