# User Service — NexTalk

Module 3 of 8. Handles register, login, JWT issuing, and profiles. Every other service depends on this — fully test it before moving on.

## Prerequisites
- Eureka Server (Module 1) running on :8761
- API Gateway (Module 2) running on :8080
- PostgreSQL running (see below)

## 1. Start PostgreSQL
```
docker run --name nextalk-postgres \
  -e POSTGRES_DB=nextalk_users \
  -e POSTGRES_USER=nextalk \
  -e POSTGRES_PASSWORD=nextalk123 \
  -p 5432:5432 -d postgres:15
```
Spring JPA auto-creates the `users` table on first startup (`ddl-auto: update`).

## 2. Run the service
```
mvn spring-boot:run
```
Starts on :8081. Check http://localhost:8761 — `USER-SERVICE` should register within ~30 seconds.

## 3. Test through the Gateway (not directly on 8081)
Register:
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username": "sriprakash",
  "email": "sri@nextalk.com",
  "password": "password123"
}
```
Expected: `{ "token": "eyJ...", "userId": 1, "username": "sriprakash" }`

Login:
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{ "email": "sri@nextalk.com", "password": "password123" }
```
Expected: `{ "token": "eyJ...", "userId": 1, "username": "sriprakash", "role": "USER" }`

Get profile (use the token from login as a Bearer token):
```
GET http://localhost:8080/api/users/me
Authorization: Bearer <token>
```

## What's inside
- `model/User.java` — entity: id, username, email, password (BCrypt hash), role (ADMIN/AGENT/USER), profilePicUrl, statusMessage, online, createdAt.
- `repository/UserRepository.java` — findByEmail, findByUsername, findByOnlineTrue, existence checks.
- `dto/` — RegisterRequest, LoginRequest, UpdateProfileRequest (inputs), AuthResponse, UserResponse (outputs).
- `security/JwtUtil.java` — generates and validates JWTs (HS256, 24h expiry, same secret as the Gateway).
- `service/AuthService.java` — register/login logic: uniqueness checks, BCrypt hashing, token issuing.
- `service/UserProfileService.java` — get/update profile, list online users.
- `controller/AuthController.java` — `/api/auth/register`, `/api/auth/login`.
- `controller/UserController.java` — `/api/users/me` (GET/PUT), `/api/users/online`.
- `config/SecurityConfig.java` — permits `/api/auth/**`, requires authentication elsewhere.
- `config/HeaderAuthenticationFilter.java` — the Gateway already validated the caller's JWT and attached `X-User-Id`/`X-User-Role` headers; this filter trusts those headers to satisfy Spring Security's `.authenticated()` check, so User Service doesn't need to re-decode JWTs itself. This only works because User Service is never called directly — only through the Gateway.
- `exception/GlobalExceptionHandler.java` — consistent JSON error shape for bad input (400), access denied (403), and unexpected errors (500).

## Important
`jwt.secret` here must exactly match the Gateway's `jwt.secret` (Module 2) — it already does in this build. If you ever change one, change both.

## Next
Module 4 — Chat Service — will use these JWT-issued user IDs to attribute messages, plus the AES-256 encryption utility for messages at rest.
