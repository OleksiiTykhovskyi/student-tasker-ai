# Known Limitations & Technical Debt

1. **Synchronous Gemini SDK Call:** RealGeminiProvider.generate() calls Google GenAI synchronously; migrating to client.aio with explicit transport timeouts is recommended for high concurrency.
2. **Static Fallback Content:** FallbackAIProvider returns a static safe response when the primary provider fails; integrating cached responses would improve offline usefulness.
3. **Local Development Auth:** POST /ask-gemini has no JWT/API token authentication because it targets local emulator development (127.0.0.1:8000).
