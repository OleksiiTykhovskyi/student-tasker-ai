# API Контракт (API Contract)

Базова адреса локального сервера: http://127.0.0.1:8000

## 1. Перевірка стану сервера
- Метод та шлях: GET /health
- Успішна відповідь (200 OK):
  {"status": "ok"}

## 2. Запит до AI-асистента
- Метод та шлях: POST /ask-gemini
- Заголовки: Content-Type: application/json
- Тіло запиту (AskRequest):
  {"prompt": "Склади план підготовки до лабораторної роботи з баз даних", "mode": "short"}
  - prompt (string, обов'язкове): текст запиту (від 2 до 1000 символів).
  - mode (string, необов'язкове, за замовчуванням "detailed"): режим деталізації відповіді ("short" або "detailed").

- Успішна відповідь (200 OK, AskResponse):
  {"answer": "1. Теорія...", "processing_time_sec": 1.41, "mode": "short"}
  - answer (string): згенерована відповідь.
  - processing_time_sec (float): час генерації в секундах.
  - mode (string): застосований режим генерації.

## 3. Коди помилок
- 400 Bad Request / 422 Unprocessable Entity — порожній або некоректний prompt, або невалідне значення mode.
- 500 Internal Server Error — відсутній або не налаштований GEMINI_API_KEY на сервері.
- 502 Bad Gateway — помилка під час звернення до зовнішнього Google Gemini API.
