# API-контракт StudentTasker AI

## `POST /ask-gemini`

### Тіло запиту (`AskRequest`)
```json
{
  "prompt": "Який протокол гарантує доставку пакетів і як?",
  "mode": "detailed",
  "context_material": "Протокол TCP забезпечує надійну доставку пакетів з підтвердженням (ACK)."
}
```
- `prompt` (string, обов'язково) — навчальний запит студента.
- `mode` (`short` | `detailed`, за замовчуванням `detailed`) — режим відповіді.
- `context_material` (string | null, до 6000 символів) — власний конспект студента.

### Відповідь (`AskResponse`)
```json
{
  "answer": "...",
  "mode": "detailed",
  "response_time_sec": 1.28,
  "provider": "real_gemini",
  "used_context": true,
  "context_status": "used"
}
```
- `used_context` (boolean) — чи було сформовано відповідь за конспектом.
- `context_status` (`used` | `not_found_in_context` | `not_provided`) — статус обробки навчального матеріалу.
