# NexTalk — AI Service

Module 5 of the NexTalk platform. Calls Groq's free LLaMA 3 API for 4 features:
thread summarization, sentiment analysis, smart replies, and translation.

Module 7b (Voice Notes) extends this same service with a 5th endpoint that
forwards recorded audio to Groq Whisper for transcription.

- Port: **8083**
- Base package: `com.nextalk.aiservice`
- Chat model: `llama3-8b-8192` via `https://api.groq.com/openai/v1/chat/completions`
- Voice model: `whisper-large-v3` via `https://api.groq.com/openai/v1/audio/transcriptions`

## 1. Get a free Groq API key

1. Sign up at https://console.groq.com
2. Create a key at https://console.groq.com/keys

## 2. Set the environment variable

```bash
# macOS / Linux
export GROQ_API_KEY=gsk_xxxxxxxxxxxxxxxxxxxx

# Windows PowerShell
setx GROQ_API_KEY "gsk_xxxxxxxxxxxxxxxxxxxx"
```

Do this in the same terminal/session you'll run the app from (or restart your terminal after `setx`).

## 3. Start Eureka first

This service registers with Eureka at `http://localhost:8761/eureka/`.
Make sure your discovery-server (Module 1) is already running.

## 4. Run the service

```bash
cd ai-service
mvn spring-boot:run
```

It will start on `http://localhost:8083` and appear in the Eureka dashboard as `AI-SERVICE`.

## 5. Test each endpoint

```bash
# Summarize
curl -X POST http://localhost:8083/api/ai/summarize \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": "room1",
    "messages": [
      {"sender": "Alice", "content": "Hey, are we still meeting at 5?"},
      {"sender": "Bob", "content": "Yes, but let'\''s push it to 6, I'\''m stuck in traffic."},
      {"sender": "Alice", "content": "Sure, 6 works. See you then."}
    ]
  }'

# Sentiment
curl -X POST http://localhost:8083/api/ai/sentiment \
  -H "Content-Type: application/json" \
  -d '{"text": "This is the third time this week the app has crashed on me!"}'

# Smart Reply
curl -X POST http://localhost:8083/api/ai/smartreply \
  -H "Content-Type: application/json" \
  -d '{"lastMessage": "Can you send me the report by tomorrow morning?"}'

# Translate
curl -X POST http://localhost:8083/api/ai/translate \
  -H "Content-Type: application/json" \
  -d '{"text": "See you at the meeting tomorrow.", "targetLanguage": "Tamil"}'

# Transcribe a voice note (Module 7b)
curl -X POST http://localhost:8083/api/ai/transcribe \
  -F "file=@/path/to/voice-note.webm"
```

## Voice Notes (Module 7b)

`POST /api/ai/transcribe` accepts `multipart/form-data` with a `file` field
(webm/mp3/wav — whatever the browser's `MediaRecorder` produces). It:

1. Forwards the audio straight through to Groq Whisper (`whisper-large-v3`).
2. Returns `{ "transcript": "..." }`.
3. If the transcript is longer than 40 words (`voice.summary-word-threshold`
   in `application.yml`), it automatically re-runs the same summarization
   logic used by `/api/ai/summarize` and adds a `"summary"` field:
   `{ "transcript": "...", "summary": "..." }`.

Note this endpoint is built with WebFlux's reactive `FilePart`, not the
Servlet `MultipartFile` — that's intentional since ai-service runs on the
reactive stack end to end. If you ever add a second file-accepting endpoint
here, follow the same `FilePart` pattern rather than `MultipartFile`.

## Run with Docker

```bash
docker build -t nextalk/ai-service .
docker run -e GROQ_API_KEY=$GROQ_API_KEY -p 8083:8083 nextalk/ai-service
```

## Troubleshooting

- **502 error, "GROQ_API_KEY is not set"** → the env var isn't visible to the process. Restart your terminal/IDE after setting it.
- **502 error, "Groq API call failed with status 401"** → key is invalid or expired, generate a new one.
- **Service not showing up in Eureka** → confirm discovery-server (port 8761) is running before starting ai-service.
- **`/transcribe` returns 400/415** → make sure the request is sent as `multipart/form-data` with the field named exactly `file`, and that the audio format is one Whisper accepts (webm, mp3, wav, m4a, etc.).
