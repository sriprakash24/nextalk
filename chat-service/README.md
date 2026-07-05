# Chat Service — NexTalk

Module 4 of 8. The real-time messaging core: WebSocket/STOMP for live delivery, MongoDB for storage (AES-256 encrypted at rest), Redis for typing indicators, Kafka producer for downstream notifications.

## Prerequisites
- Eureka Server (:8761), API Gateway (:8080), User Service (:8081) all running
- MongoDB, Redis, and (optionally, for now) Kafka running — see below

## 1. Start MongoDB and Redis
```
docker run --name nextalk-mongo -e MONGO_INITDB_DATABASE=nextalk_chat -p 27017:27017 -d mongo:7
docker run --name nextalk-redis -p 6379:6379 -d redis:7
```

## 2. (Optional for now) Start Kafka
Chat Service will start fine without Kafka — publishing to `chat-events` just fails silently in the background until Notification Service (Module 6) exists to consume it. To have it ready now, single-node KRaft mode (no Zookeeper needed):
```
docker run --name nextalk-kafka -p 9092:9092 -d \
  -e KAFKA_ENABLE_KRAFT=yes \
  -e KAFKA_CFG_PROCESS_ROLES=broker,controller \
  -e KAFKA_CFG_NODE_ID=1 \
  -e KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=1@localhost:9093 \
  -e KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093 \
  -e KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  -e KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER \
  -e ALLOW_PLAINTEXT_LISTENER=yes \
  bitnami/kafka:latest
```

## 3. Run the service
```
mvn spring-boot:run
```
Starts on :8082. Check http://localhost:8761 — `CHAT-SERVICE` should register.

## 4. Test
**Create a room** (through the Gateway, with a Bearer token from User Service):
```
POST http://localhost:8080/api/rooms
Authorization: Bearer <token>
Content-Type: application/json

{ "name": "General", "type": "GROUP", "memberIds": ["1", "2"] }
```

**Connect over WebSocket** from a STOMP client (e.g. the React frontend in Module 8, or a tool like `stomp-websocket` in Postman/a browser console):
- Connect to `ws://localhost:8080/ws` (through the Gateway) or `ws://localhost:8082/ws` directly
- Subscribe to `/topic/room/{roomId}`
- Send to `/app/chat.send` with body:
```json
{ "roomId": "<id from create room>", "senderId": "1", "senderName": "sriprakash", "content": "hey", "type": "TEXT" }
```
You should see the message arrive on the `/topic/room/{roomId}` subscription instantly — that's the STOMP broadcast the guide describes.

**Fetch history:**
```
GET http://localhost:8080/api/rooms/{roomId}/messages?page=0&size=20
```
Content comes back decrypted — check MongoDB directly (`db.messages.find()`) and you'll see the stored `content` field is ciphertext, confirming encryption-at-rest is working.

## What's inside
- `config/WebSocketConfig.java` — STOMP endpoint at `/ws` (with SockJS fallback), app prefix `/app`, broker prefix `/topic`.
- `config/KafkaProducerConfig.java` / `config/RedisConfig.java` — producer and Redis template beans.
- `model/Message.java`, `model/Room.java` — MongoDB documents matching the guide's spec exactly.
- `repository/` — Spring Data MongoDB repositories.
- `util/MessageEncryptionUtil.java` — the AES-256/GCM utility straight from the guide's Security Layer section, wired to `encryption.key` in `application.yml`.
- `service/ChatService.java` — encrypt → save → broadcast decrypted → publish Kafka event, on every send. Also handles seen-status and room listing.
- `service/TypingService.java` — Redis holds a 5-second TTL "is typing" flag per user+room (auto-clears if a tab closes mid-type) while the actual push to browsers goes over STOMP.
- `controller/ChatController.java` — the three STOMP handlers: `/app/chat.send`, `/app/chat.typing`, `/app/chat.seen`.
- `controller/RoomController.java` — REST: list/create rooms, paginated message history, mark-seen.

## Important
`encryption.key` must be exactly 32 characters (256 bits) — the one in `application.yml` already is. If you change it, every previously-encrypted message becomes undecryptable, since GCM ties ciphertext to the exact key used to create it.

## Next
Module 5 — AI Service (Groq + LLaMA 3) — will read decrypted message content for sentiment analysis and smart replies.
