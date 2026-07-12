# arivoli-orchestration-service

Frontend-facing orchestration layer for Arivoli applications. This service composes responses from backend microservices and exposes a single, frontend-friendly API.

## Purpose

The orchestration service sits between client applications (web, mobile) and domain microservices. It coordinates multi-step workflows such as signup, signin, onboarding, and dashboard loading without owning business data.

## Why this service exists

- **Single API for clients:** Frontends call one service instead of multiple backend APIs.
- **Workflow composition:** Combines auth tokens and user profile data into unified responses.
- **Resilience rules:** Applies product rules such as allowing signin when the user profile service is temporarily unavailable.
- **Security boundary:** Validates JWT for protected routes and forwards credentials to downstream services.

## What this service owns

- Orchestration workflows (signup, signin, me, dashboard, onboarding, logout)
- Frontend-oriented request/response DTOs
- Service-to-service HTTP clients (OpenFeign)
- Authorization header forwarding
- Downstream error mapping to safe client messages

## What this service does NOT own

- Authentication data (users, passwords, tokens storage)
- User profile, contact, address, or preference persistence
- Role/permission definitions
- Domain business logic for future modules

## Architecture

```
Internet / integration clients
        │
        ▼
  Orchestration (public)          Private network (Cloud Run)
  /app-api/v1/...          ──►    /api/auth/v1/...
  Port 8500                ──►    /api/user/v1/...
```

- **Orchestration** is the only service exposed to the internet — used by the micro frontend shell, mobile apps, and third-party integrations.
- **Auth, user, and future domain services** run on private networking. They are called internally by orchestration via Feign; direct public access can be restricted later in Cloud Run ingress settings.
- The `/app-api` prefix is intentionally distinct from internal `/api/{service}` paths so public and private APIs are never confused at the gateway or load balancer.

## Relation with other services

| Service | Port | Context path | Responsibility |
|---------|------|--------------|----------------|
| **arivoli-orchestration-service** | 8500 | `/app-api` | Public-facing API composition (internet) |
| **arivoli-auth-service** | 8082 | `/api/auth` | Identity, tokens, superadmin setup (private) |
| **arivoli-user-service** | 8083 | `/api/user` | User profile, contact, preferences (private) |

Downstream paths used by Feign clients:

- Auth: `{services.auth.base-url}/api/auth/v1/...`
- User: `{services.user.base-url}/api/user/v1/users/...`

## API list

Base URL (local): `http://localhost:8500/app-api/v1`

### Public

| Method | Path | Description |
|--------|------|-------------|
| GET | `/setup-required` | Check if first superadmin setup is required |
| POST | `/setup-superadmin` | Create first superadmin |
| POST | `/signup` | Register and optionally create profile |
| POST | `/signin` | Sign in with combined auth + profile response |
| POST | `/refresh` | Refresh access token |
| POST | `/auth/login` | Login facade — sets HttpOnly session cookies |
| POST | `/auth/signup` | Signup facade — sets HttpOnly session cookies |
| GET | `/auth/session` | Session check + sliding idle refresh |
| POST | `/auth/logout` | Clears cookies and revokes refresh token |

### Protected (Bearer JWT required)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/logout` | Logout and invalidate refresh token |
| GET | `/me` | Combined auth identity + user profile |
| GET | `/dashboard` | Dashboard summary for home screen |
| POST | `/onboarding/profile` | Create user profile during onboarding |
| PUT | `/onboarding/contact` | Update contact during onboarding |
| PUT | `/onboarding/preferences` | Update preferences during onboarding |

## Local setup

### Prerequisites

- Java 21
- Running **arivoli-auth-service** on port 8082
- Running **arivoli-user-service** on port 8083
- Same `JWT_SECRET` across all three services

### Configure secrets

```bash
cp env/env.local.example env/env.local.dev
```

Edit `env/env.local.dev` and set a strong `JWT_SECRET` (at least 32 characters).

### Run

```bash
./gradlew bootRun
```

Service starts at: `http://localhost:8500/app-api`

Health check: `http://localhost:8500/app-api/actuator/health`

Swagger UI: `http://localhost:8500/app-api/swagger-ui.html`

## Environment variables

| Variable | Description | Default |
|----------|-------------|---------|
| `JWT_SECRET` | Shared HMAC secret for JWT validation | required |
| `SPRING_PROFILES_ACTIVE` | Active profile (`local`, `docker`, `gcp`, etc.) | `local` |
| `AUTH_SERVICE_URL` | Auth service base URL (cloud profiles) | docker service name |
| `USER_SERVICE_URL` | User service base URL (cloud profiles) | docker service name |

## Sample curl commands

### Check setup required

```bash
curl http://localhost:8500/app-api/v1/setup-required
```

### Sign up

```bash
curl -X POST http://localhost:8500/app-api/v1/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demo",
    "email": "demo@example.com",
    "password": "password123",
    "displayName": "Demo User"
  }'
```

### Sign in

```bash
curl -X POST http://localhost:8500/app-api/v1/signin \
  -H "Content-Type: application/json" \
  -d '{
    "usernameOrEmail": "demo@example.com",
    "password": "password123"
  }'
```

### Get current user (protected)

```bash
curl http://localhost:8500/app-api/v1/me \
  -H "Authorization: Bearer <access-token>"
```

### Dashboard (protected)

```bash
curl http://localhost:8500/app-api/v1/dashboard \
  -H "Authorization: Bearer <access-token>"
```

## Frontend usage flow

1. **App launch:** Call `GET /setup-required`. If `setupRequired=true`, show superadmin setup screen.
2. **Registration / login:** Prefer `POST /auth/signup` or `POST /auth/login` (HttpOnly session cookies).
3. **Onboarding:** If response has `onboardingRequired=true`, guide user through profile/contact/preferences endpoints.
4. **Authenticated session:** Rely on session cookies; call `GET /auth/session` to verify / slide idle timeout.
5. **Home/dashboard:** Call `GET /dashboard` (cookies or Bearer).
6. **Logout:** Call `POST /auth/logout`.

### Session idle timeout

| Profile | Default idle | Cookie Secure |
|---------|--------------|---------------|
| `local` / `docker` | `2m` | `false` |
| `gcp` / `aws` / `azure` | `1h` | `true` |

Override with `APP_SESSION_IDLE_TIMEOUT` (e.g. `1h`). See `env/env.production.example`.

## Future roadmap

- Compose additional domain services (courses, billing, notifications)
- Add BFF caching for read-heavy dashboard endpoints
- Circuit breakers and retries for downstream resilience
- Aggregated OpenAPI spec for frontend code generation
- Rate limiting and request shaping at the edge

## Build and test

```bash
./gradlew clean build
```

## Docker

Build from this service repository root (Maan libs resolve from Maven Central):

```bash
docker build -t arivoli-orchestration-service .
cp env/env.docker.example env/env.docker.dev
docker run --rm --env-file env/env.docker.dev -p 8500:8500 arivoli-orchestration-service
```

### Full local stack (auth + user + orchestration)

Requires sibling checkouts of `arivoli-auth-service` and `arivoli-user-service`, plus MySQL on the host with `arivoli_auth_db` / `arivoli_user_db`:

```bash
cp env/env.docker.example env/env.docker.dev
cp ../arivoli-auth-service/env/env.docker.example ../arivoli-auth-service/env/env.docker.dev
cp ../arivoli-user-service/env/env.docker.example ../arivoli-user-service/env/env.docker.dev
docker compose up --build
```

Compose wires Feign to `http://arivoli-auth-service:8082` and `http://arivoli-user-service:8083`.

## Cloud Run (GCP)

See **[deploy/GCP.md](deploy/GCP.md)**.

- Port **8500**
- No Cloud SQL attachment
- Requires `AUTH_SERVICE_URL` and `USER_SERVICE_URL` (Cloud Run HTTPS origins of auth + user)
- Session idle timeout **1h** in production
- Public front door: map `https://arivoliacademy.com/app-api` → this service
