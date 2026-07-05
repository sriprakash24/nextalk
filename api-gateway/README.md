# API Gateway — NexTalk

Module 2 of 8. Single entry point for the React frontend — every request goes through here before reaching a backend service.

## Prerequisites
Eureka Server (Module 1) must already be running on http://localhost:8761.

## Run locally
```
mvn spring-boot:run
```
Gateway starts on http://localhost:8080. Check the Eureka dashboard — you should now see `API-GATEWAY` registered.

## Run with Docker
```
docker build -t nextalk-gateway .
docker run -p 8080:8080 nextalk-gateway
```
If Eureka is also in Docker, run this container on the same Docker network so `localhost:8761` in `application.yml` resolves — otherwise override `eureka.client.service-url.defaultZone` with `--add-host` or an env var pointing at the Eureka container.

## What's inside
- `ApiGatewayApplication.java` — `@EnableDiscoveryClient` registers this Gateway with Eureka.
- `filter/JwtAuthFilter.java` — a `GlobalFilter` that runs on every request. Skips validation for `/api/auth/**` (login/register — no token exists yet). Everything else must carry `Authorization: Bearer <token>`. On success it decodes the JWT and forwards `X-User-Id` and `X-User-Role` headers to whichever backend service handles the request, so User/Chat/AI/etc. never need to touch JWT logic themselves.
- `config/CorsConfig.java` — allows the React dev server (`localhost:3000`) to call the Gateway with credentials.
- `application.yml` — defines the 5 routes (User, Chat, AI, Notification, File services), all resolved dynamically through Eureka via `lb://SERVICE-NAME`.

## Important
The JWT secret here (`jwt.secret` in `application.yml`) **must exactly match** the secret used by User Service (Module 3) when it signs tokens at login — otherwise every request will get a 401 here even with a real token. Module 3 will reuse this same secret.

## Testing without User Service yet
You can't fully test protected routes until Module 3 (User Service) exists to issue real tokens. For now, confirm the Gateway itself is healthy:
```
curl http://localhost:8080/actuator/health
```

## Next
Module 3 — User Service — will issue the JWTs this Gateway validates, and will be the first real service to appear as a route target.
