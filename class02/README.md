# Class 02: Customer Support Reply API

A Spring Boot and Spring AI API that writes replies to customer complaints, with a choice of two Groq models, usage metadata and streaming.

## What's new
- Uses Spring AI's `ChatClient` instead of calling the LLM with `RestClient`
- Two Groq models, selected with a `provider` query parameter
- System prompt kept in a template file with parameters
- Request validation and record DTOs
- Token usage and finish reason in the response
- Streaming replies with `Flux<String>`
- - Automatic fallback to the other model if a call fails (`/reply` endpoint)

## Run it
Set the `GROQ_API_KEY` environment variable, along with any others referenced in `application.yml`, then run the main class. The app runs on port 8080.

## Endpoints

| Method | Path | Returns |
|--------|------|---------|
| POST | `/api/v1/support/reply?provider=primary` | Reply with metadata |
| POST | `/api/v1/support/reply/stream` | Streamed reply text (primary model) |

## Providers

| `provider` | Model |
|------------|-------|
| `primary` (default) | `openai/gpt-oss-120b` |
| `secondary` | `openai/gpt-oss-20b` |

Any other value returns `400 Bad Request`.

## Try it (PowerShell)

Define the request body:

```powershell
$body = '{"customerName":"Aditya","complaint":"My food order arrived 10 minutes late. Please look into this.","tone":"polite"}'
```

### Primary model

```powershell
$body | curl.exe -X POST "http://localhost:8080/api/v1/support/reply?provider=primary" -H "Content-Type: application/json" --data-binary "@-"
```

```json
{
  "reply": "Dear Aditya,\n\nWe’re sorry to hear your order arrived later than expected. Our team will investigate the delay and get back to you as soon as possible. Thank you for bringing this to our attention.",
  "model": "openai/gpt-oss-120b",
  "inputTokens": 164,
  "outputTokens": 101,
  "finishReason": "STOP"
}
```

### Secondary model

```powershell
$body | curl.exe -X POST "http://localhost:8080/api/v1/support/reply?provider=secondary" -H "Content-Type: application/json" --data-binary "@-"
```

```json
{
  "reply": "Hi Aditya,\n\nThank you for letting us know about the delay. Our team will look into this issue and get back to you as soon as possible.",
  "model": "openai/gpt-oss-20b",
  "inputTokens": 164,
  "outputTokens": 73,
  "finishReason": "STOP"
}
```

These are sample runs, so replies and output token counts will vary.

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

### Prompts, metadata and streaming
- `.content()` returns only text, while `.chatResponse()` also exposes metadata
- DTOs keep the API independent of Spring AI's response structure
- Streaming shows the reply as it's generated

### Using multiple models
- Each model can have its own `ChatModel` and `ChatClient` bean
- `@Qualifier` tells Spring which bean to inject
- A request parameter can select the model without duplicating the endpoint
- Turning off the auto-configured chat model avoids a clash with custom beans