# NexTalk — React Frontend (Module 8)

Complete chat UI for the NexTalk platform: auth, real-time chat, AI panel (smart replies,
summarize, sentiment, voice-note transcription), file sharing, and an admin dashboard.

## Stack

- React 18 + Vite
- Tailwind CSS v3
- Redux Toolkit (`authSlice`, `chatSlice`, `notifSlice`)
- Axios (REST) + SockJS/StompJS (WebSocket)
- React Router v6

## 1. Install & run

```bash
cd frontend
npm install
npm run dev
```

The app runs at **http://localhost:3000** and talks to the API Gateway at
**http://localhost:8080** (see `src/services/apiClient.js` — change `API_BASE_URL` there if
your gateway runs elsewhere).

Make sure these are already up before you open the app:
- Eureka + API Gateway (8080)
- user-service, chat-service, ai-service, notification-service, file-service
- Kafka, Redis, your DB

## 2. Folder structure

```
frontend/src/
├── components/
│   ├── auth/      LoginPage, RegisterPage
│   ├── chat/      ChatWindow, MessageBubble, MessageInput, TypingIndicator, SentimentBadge
│   ├── ai/        AIPanel, SmartReplyChips, SummarizeButton
│   ├── files/     FileUpload, FileMessage
│   ├── admin/     AdminDashboard, UserTable, RoomTable
│   └── common/    Navbar, Sidebar, MainLayout, ProtectedRoute
├── store/         index.js, authSlice.js, chatSlice.js, notifSlice.js
├── services/      apiClient.js, authService.js, chatService.js, aiService.js, fileService.js
├── hooks/         useWebSocket.js
├── utils/         tokenHelper.js
├── App.jsx        Routes
└── main.jsx        Entry point, Redux Provider
```

## 3. Auth flow

- `LoginPage` → `POST /api/auth/login` → expects `{ token, user: { id, username, email, role } }`
- `RegisterPage` → `POST /api/auth/register`. If the response includes a `token`, the user is
  logged straight in; otherwise they're sent to `/login`.
- The JWT is stored in `localStorage` (`tokenHelper.js`) and attached to every request by
  `apiClient.js`. A `401` response anywhere clears auth and bounces to `/login` automatically.
- `/admin` is gated by `ProtectedRoute requireRole="ADMIN"` — non-admins are redirected to `/chat`.

## 4. Real-time chat

`useWebSocket(roomId, token)` connects SockJS to `{API_BASE_URL}/ws`, authenticates with the
JWT, and subscribes to:
- `/topic/room/{roomId}` — incoming chat messages → dispatched into `chatSlice`
- `/topic/typing/{roomId}` — typing indicator events → dispatched into `chatSlice`

It returns `sendMessage(content, type)` (publishes to `/app/chat.send`) and
`sendTyping(username, isTyping)` (publishes to `/app/chat.typing`).

## 5. AI features

- **Smart replies** (`AIPanel` + `SmartReplyChips`) — whenever the *other* person's message
  arrives, the panel calls `POST /api/ai/smartreply` with the last 10 messages and shows up to
  3 suggestion chips. Clicking one fills `MessageInput`.
- **Summarize** (`SummarizeButton`) — calls `POST /api/ai/summarize` with the last 30 messages
  and shows the result in a modal.
- **Sentiment** (`SentimentBadge`) — expects each message object to already carry a
  `sentiment: 'POSITIVE' | 'NEUTRAL' | 'FRUSTRATED'` field (set server-side, e.g. by chat-service
  calling ai-service when a message is saved).
- **Voice notes** (mic button in `MessageInput`) — records audio with `MediaRecorder`, uploads
  the blob to `POST /api/ai/transcribe` (Module 7b), and sends the returned transcript (plus an
  auto-summary if the clip was long) as chat messages. This is the "record a bug report, watch
  it get transcribed and summarized" demo moment.

## 6. File sharing

`FileUpload` posts to `POST /api/files/upload` and, on success, sends a `FILE`-type chat message
whose `content` is the JSON-encoded `{ url, filename, contentType, size }` from file-service.
`FileMessage` renders images inline and everything else as a download card.

## 7. A note on chat-service REST endpoints

The spec only names the *functions* needed (`getRooms`, `createRoom`, `getMessages`,
`markSeen`), not exact URLs, so `chatService.js` assumes a conventional REST shape:

| Function | Endpoint |
|---|---|
| `getRooms()` | `GET /api/rooms` |
| `createRoom(name)` | `POST /api/rooms` |
| `getMessages(roomId)` | `GET /api/rooms/{roomId}/messages` |
| `markSeen(roomId)` | `POST /api/rooms/{roomId}/seen` |

Same for the admin endpoints used by `UserTable`/`RoomTable` (`GET/PUT /api/admin/users*`,
`GET/PUT /api/admin/rooms*`). **If your chat-service or gateway uses different paths, these are
the only places to change** — everything else (Redux, components, WebSocket) is decoupled from
the exact URL strings.

## 8. Message sentiment/seen fields

`MessageBubble` expects each message object to look like:

```json
{
  "id": "uuid",
  "roomId": "uuid",
  "senderId": "uuid",
  "senderName": "jane",
  "content": "text or JSON file-meta",
  "type": "TEXT | FILE | VOICE",
  "sentiment": "POSITIVE | NEUTRAL | FRUSTRATED",
  "timestamp": 1234567890,
  "seen": false,
  "delivered": true
}
```

Adjust `chatSlice.js` / `MessageBubble.jsx` if chat-service's actual message shape differs.

## 9. Build for production

```bash
npm run build
npm run preview   # sanity-check the production build locally
```

## 10. Known gaps / things to wire up on the backend side

These aren't bugs in the frontend — they're places where the frontend is ready but needs a
matching field or endpoint from your services to fully light up:

- **Voice-note summary field** — `MessageInput` now sends transcribed voice notes as one
  message: `{ roomId, content: transcript, type: 'VOICE', summary }` (only when Whisper's
  auto-summary kicked in). `MessageBubble` already renders `message.summary` inline under the
  bubble. Make sure chat-service's message model persists and echoes back a `summary` field, or
  it'll just be dropped silently.
- **Online users list** — `Sidebar` renders an "Online" section from `chat.onlineUsers` in
  Redux, and `chatSlice` has a `setOnlineUsers` action ready to receive it, but nothing
  dispatches it yet — the spec's WebSocket hook only wires up `/topic/room/{roomId}` and
  `/topic/typing/{roomId}`, no presence topic. Once your backend publishes presence (e.g.
  `/topic/presence`), subscribe to it in `useWebSocket.js` and dispatch `setOnlineUsers`.
- **File messages** — `MessageBubble` parses `message.content` as JSON to get
  `{ url, filename, contentType, size }` if the backend hasn't already attached a `message.file`
  object itself. Either is fine, just don't strip/re-encode the content on the way through
  chat-service or the parse will fail and the bubble will render blank.

