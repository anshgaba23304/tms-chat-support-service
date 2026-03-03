# TMS Chat Support

Spring Boot API for TMS Chat Support (onboarding flow, session-based chat).

## Tech

Spring Boot, Spring AI (Ollama), PostgreSQL, JDBC.

## Run

```bash
./mvnw spring-boot:run
```

**Port:** 8020

## Endpoints

- `POST /api/chat` — session-based chat (send `sessionId` + `message`)
- `GET /api/onboarding/check?orgId=...` — direct onboarding check
- `POST /api/chat/onboarding` — ask in natural language (body: `message`, optional `orgId`)

## Git setup

See `SETUP-GIT.md` for creating the GitHub repo and pushing.
