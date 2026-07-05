# NexTalk — Notification Service

Module 6 of the NexTalk platform. Consumes Kafka events from Chat Service and
maintains unread-message counters and online presence in Redis.

- Port: **8084**
- Base package: `com.nextalk.notificationservice`
- Kafka topic consumed: `chat-events`

## 1. Start Kafka and Redis

```bash
# Redis (skip if already running from Module 4)
docker run --name nextalk-redis -p 6379:6379 -d redis:7

# Kafka (using Bitnami's all-in-one KRaft image - no Zookeeper needed)
docker run --name nextalk-kafka -p 9092:9092 \
  -e KAFKA_CFG_NODE_ID=0 \
  -e KAFKA_CFG_PROCESS_ROLES=controller,broker \
  -e KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093 \
  -e KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT \
  -e KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=0@nextalk-kafka:9093 \
  -e KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER \
  -e KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  -d bitnami/kafka:3.7
```

If Chat Service (Module 4) is already producing to `chat-events`, you can reuse
that same Kafka container instead of starting a new one.

## 2. Start Eureka

Discovery-server (Module 1) must be running at `http://localhost:8761` before you start this service.

## 3. Run the service

```bash
cd notification-service
mvn spring-boot:run
```

It starts on `http://localhost:8084` and registers with Eureka as `NOTIFICATION-SERVICE`.

## 4. How it works

1. Chat Service sends a message → publishes `{messageId, roomId, senderId, memberIds}` to the `chat-events` Kafka topic.
2. `KafkaConsumer` here picks it up and increments `unread:{userId}:{roomId}` in Redis for every member except the sender.
3. Frontend polls `GET /api/notifications/unread` to show badge counts.
4. When a user opens a room, frontend calls `DELETE /api/notifications/unread/{roomId}` to clear the badge.
5. Frontend calls `POST /api/notifications/online` every ~30s while the tab is active to keep the user's presence key alive (60s TTL).

## 5. Test the REST endpoints

All endpoints require an `X-User-Id` header (same convention as Chat Service).

```bash
# Get unread counts for a user
curl http://localhost:8084/api/notifications/unread \
  -H "X-User-Id: user1"

# Mark a room as read
curl -X DELETE http://localhost:8084/api/notifications/unread/room1 \
  -H "X-User-Id: user1"

# Mark user online (refresh presence TTL)
curl -X POST http://localhost:8084/api/notifications/online \
  -H "X-User-Id: user1"
```

## 6. Manually publish a test Kafka event

If Chat Service isn't wired up yet, you can push a fake event straight into Kafka to test the consumer:

```bash
docker exec -it nextalk-kafka kafka-console-producer.sh \
  --broker-list localhost:9092 --topic chat-events
```

Then paste this line and press Enter:

```json
{"messageId":"m1","roomId":"room1","senderId":"user2","memberIds":["user1","user2"]}
```

Now check `GET /api/notifications/unread` for `user1` — it should show `{"room1": 1}`.

## Run with Docker

```bash
docker build -t nextalk/notification-service .
docker run -p 8084:8084 nextalk/notification-service
```

## Troubleshooting

- **Consumer never receives events** → confirm `spring.kafka.bootstrap-servers` matches the Kafka container's advertised listener, and that Chat Service is publishing to the exact topic name `chat-events`.
- **Redis connection refused** → make sure the Redis container from Module 4 is running on `localhost:6379`.
- **`Missing required header: X-User-Id`** → all 3 REST endpoints require this header; the API Gateway (or your frontend auth interceptor) should inject it.
