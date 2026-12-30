# Class 02: Customer Support Reply API

A Spring Boot and Spring AI API that writes replies to customer complaints, with usage metadata and streaming.

## What's new
- Uses Spring AI's `ChatClient` instead of calling the LLM with `RestClient`
- System prompt kept in a template file with parameters
- Request validation and record DTOs
- Token usage and finish reason in the response
- Streaming replies with `Flux<String>`

## Run it
Set the environment variables referenced in `application.yml`, then run the main class. The app runs on port 8080.

## Endpoints

| Method | Path | Returns |
|--------|------|---------|
| POST | `/api/v1/support/reply` | Reply with metadata |
| POST | `/api/v1/support/reply/stream` | Streamed reply text |

## Try it (PowerShell)

Define the request body:

```powershell
$body = '{"customerName":"Aditya","complaint":"My food order arrived 10 minutes late. Please look into this.","tone":"polite"}'
```

### Reply with metadata

```powershell
$body | curl.exe -X POST "http://localhost:8080/api/v1/support/reply" -H "Content-Type: application/json" --data-binary "@-"
```

Response format:

```json
{
  "reply": "...",
  "model": "...",
  "inputTokens": 0,
  "outputTokens": 0,
  "finishReason": "..."
}
```

### Streaming reply

```powershell
$body | curl.exe -N -X POST "http://localhost:8080/api/v1/support/reply/stream" -H "Content-Type: application/json" --data-binary "@-"
```

The reply arrives in chunks as Server-Sent Events, without metadata.

## Validation

| Field | Rule |
|-------|------|
| `customerName` | Required, up to 200 characters |
| `complaint` | Required, 30 to 100 characters |
| `tone` | Required: `polite`, `apologetic`, `formal` or `friendly` |

## Reply rules
The system prompt (`system-prompt.st`) tells the model to:
- Use the requested tone
- Address the customer by name
- Keep the reply under 4 lines
- Never promise a refund, only that the team will check and follow up

## What I learned
- `.content()` returns only text, while `.chatResponse()` also exposes metadata
- DTOs keep the API independent of Spring AI's response structure
- Streaming shows the reply as it's generated