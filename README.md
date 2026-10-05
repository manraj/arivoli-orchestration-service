# arivoli-orchestration-service

Frontend-facing orchestration layer (BFF) for Arivoli applications. Composes auth, user, and ecommerce microservices into a single client API.

| | |
|---|---|
| **Port** | `8500` |
| **Context path** | `/app-api` |
| **Health** | `GET /app-api/actuator/health` |
| **Swagger (local)** | `http://localhost:8500/app-api/swagger-ui.html` |
| **Database** | None — stateless |

## Purpose

- Single API for web/mobile clients (`/app-api/v1/...`)
- Signup/signin workflows with combined auth + profile responses
- HttpOnly session cookies (`/auth/login`, `/auth/signup`, `/auth/session`)
- Proxy to ecommerce admin and storefront APIs
- JWT validation and downstream Feign calls

## Architecture

```
Browser / UI (:5173)
        │  /app-api/*
        ▼
  Orchestration (:8500)  ──►  Auth (:8082)     /api/auth/v1/...
        │                ──►  User (:8083)     /api/user/v1/...
        │                ──►  Ecommerce (:8084) /api/ecommerce/v1/...
        ▼
  PostgreSQL (:5432)  ← auth, user, ecommerce (not orchestration)
```

## Related services

| Service | Port | Context | Repo |
|---------|------|---------|------|
| **Orchestration** (this) | 8500 | `/app-api` | `arivoli-orchestration-service` |
| Auth | 8082 | `/api/auth` | `arivoli-auth-service` |
| User | 8083 | `/api/user` | `arivoli-user-service` |
| Ecommerce | 8084 | `/api/ecommerce` | `arivoli-ecommerce-service` |
| Sri Raja UI | 5173 | `/` | `sri-raja-super-mart-ui` |

Feign base URLs are **origins only** (no context path): e.g. `http://localhost:8082`, not `…/api/auth`.

---

## Local development

### Prerequisites

- Java 21
- Sibling repos: auth, user, ecommerce (for full stack)
- Docker (recommended for PostgreSQL)
- **Same JWT secret** in auth (`AUTH_JWT_SECRET`), user/ecommerce/orchestration (`JWT_SECRET`)

### Quick reference — startup order (host bootRun)

| # | Component | Port | Command / location |
|---|-----------|------|-------------------|
| 1 | **PostgreSQL** | 5432 | `docker compose -f docker-compose.postgres.yml up -d` (this repo) |
| 2 | Auth | 8082 | `./gradlew bootRun` in `arivoli-auth-service` |
| 3 | User | 8083 | `./gradlew bootRun` in `arivoli-user-service` |
| 4 | Ecommerce | 8084 | `./gradlew bootRun` in `arivoli-ecommerce-service` |
| 5 | **Orchestration** | 8500 | `./gradlew bootRun` (this repo) |
| 6 | UI (optional) | 5173 | `npm run dev` in `sri-raja-super-mart-ui` |

Auth and user default to **`h2`** unless `env/env.local.dev` sets `SPRING_PROFILES_ACTIVE=local`. Ecommerce defaults to **`local`** (PostgreSQL).

### Step 1 — Shared PostgreSQL (optional but recommended)

Creates `arivoli_auth_db`, `arivoli_user_db`, `arivoli_ecommerce_db`:

```bash
docker compose -f docker-compose.postgres.yml up -d
```

Default credentials: `postgres` / `postgres` on `localhost:5432`.  
Override: copy `env/env.postgres.example` → `.env` in this directory.

Stop: `docker compose -f docker-compose.postgres.yml down`  
Reset data: `docker compose -f docker-compose.postgres.yml down -v`

In each backend `env/env.local.dev`:

```properties
SPRING_PROFILES_ACTIVE=local
DB_HOST=localhost
DB_PORT=5432
DB_USERNAME=postgres
DB_PASSWORD=postgres
```

### Step 2 — Configure orchestration

```bash
cp env/env.local.example env/env.local.dev
```

Edit `env/env.local.dev`:

```properties
SPRING_PROFILES_ACTIVE=local
JWT_SECRET=<same-as-auth-AUTH_JWT_SECRET>
AUTH_SERVICE_URL=http://localhost:8082
USER_SERVICE_URL=http://localhost:8083
ECOMMERCE_SERVICE_URL=http://localhost:8084
ORGANIZATION_SERVICE_URL=http://localhost:8085
APP_CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3001,http://localhost:8080
```

### Step 3 — Run orchestration

```bash
./gradlew bootRun
```

Verify:

```bash
curl http://localhost:8500/app-api/actuator/health
curl http://localhost:8500/app-api/v1/setup-required
```

### UI integration

In `sri-raja-super-mart-ui`, Vite proxies `/app-api` → `http://localhost:8500`. Run `npm run dev` and open `http://localhost:5173`.

Session cookies (local): idle **2h**, `Secure=false`, name `__session`.

---

## Docker

### Postgres only (backends on host)

```bash
docker compose -f docker-compose.postgres.yml up -d
```

### Full container stack

PostgreSQL + auth + user + orchestration:

```bash
cp env/env.docker.example env/env.docker.dev
cp ../arivoli-auth-service/env/env.docker.example ../arivoli-auth-service/env/env.docker.dev
cp ../arivoli-user-service/env/env.docker.example ../arivoli-user-service/env/env.docker.dev
docker compose up --build
```

Ecommerce and organization are **not** in Compose yet — run them on the host or add to compose separately. Set `ECOMMERCE_SERVICE_URL=http://host.docker.internal:8084` and `ORGANIZATION_SERVICE_URL=http://host.docker.internal:8085` if orchestration runs in Docker and those services on the host.

### Single orchestration container

```bash
docker build -t arivoli-orchestration-service .
cp env/env.docker.example env/env.docker.dev
docker run --rm --env-file env/env.docker.dev -p 8500:8500 arivoli-orchestration-service
```

---

## Environment variables

| Variable | Description | Local example |
|----------|-------------|---------------|
| `SPRING_PROFILES_ACTIVE` | Profile | `local` |
| `PORT` | Server port | `8500` |
| `JWT_SECRET` | Shared HMAC secret | must match auth |
| `AUTH_SERVICE_URL` | Auth origin (no path) | `http://localhost:8082` |
| `USER_SERVICE_URL` | User origin | `http://localhost:8083` |
| `ECOMMERCE_SERVICE_URL` | Ecommerce origin | `http://localhost:8084` |
| `ORGANIZATION_SERVICE_URL` | Organization origin | `http://localhost:8085` |
| `APP_CORS_ALLOWED_ORIGINS` | CORS | `http://localhost:5173,...` |
| `APP_SESSION_IDLE_TIMEOUT` | Session idle | `2h` |
| `APP_SESSION_COOKIE_SECURE` | Cookie Secure flag | `false` (local), `true` (prod) |

Templates: `env/env.local.example`, `env/env.docker.example`, `env/env.gcp.example`, `env/env.production.example`

---

## API overview

Base URL (local): `http://localhost:8500/app-api/v1`

| Method | Path | Access |
|--------|------|--------|
| GET | `/setup-required` | Public |
| POST | `/setup-superadmin` | Public |
| POST | `/signup`, `/signin`, `/refresh` | Public |
| POST | `/auth/login`, `/auth/signup` | Public (session cookies) |
| GET | `/auth/session` | Public (cookie session) |
| POST | `/auth/logout` | Public |
| GET | `/me`, `/dashboard` | Protected |
| POST/PUT | `/onboarding/*` | Protected |
| * | `/admin/ecommerce/v1/*` | Protected (admin JWT) |
| GET | `/ecommerce/v1/products` | Public storefront |

See service READMEs for downstream paths.

---

## Build & test

```bash
./gradlew clean build
```

---

## Deployment

### Recommended cloud deploy order

Deploy domain services first, then wire URLs into orchestration:

| Order | Service | Cloud Run name (typical) | Port |
|-------|---------|--------------------------|------|
| 1 | Auth | `arivoli-auth-service` | 8082 |
| 2 | User | `arivoli-user-service` | 8083 |
| 3 | Ecommerce | `arivoli-ecommerce-service` | 8084 |
| 4 | **Orchestration** | `arivoli-orchestrator-service` | 8500 |

After each deploy, capture `status.url` and update the next service's env file.

### GCP Cloud Run (summary)

Full runbook: **[deploy/GCP.md](deploy/GCP.md)**

| Item | Value |
|------|-------|
| Port | `8500` |
| Profile | `gcp` |
| Database | **None** — no Cloud SQL on orchestration |
| Image | `…/arivoli-services/arivoli-orchestration-service` |
| Secrets | `JWT_SECRET=arivoli-jwt-secret:latest` |
| Service name | `arivoli-orchestrator-service` (note spelling) |

**Env file** (`env/env.gcp.prod.yaml`):

```yaml
SPRING_PROFILES_ACTIVE: gcp
APP_ENV: prod
AUTH_SERVICE_URL: https://arivoli-auth-service-xxxxx-as.a.run.app
USER_SERVICE_URL: https://arivoli-user-service-yyyyy-as.a.run.app
ECOMMERCE_SERVICE_URL: https://arivoli-ecommerce-service-zzzzz-as.a.run.app
ORGANIZATION_SERVICE_URL: https://arivoli-organization-service-wwwww-as.a.run.app
APP_CORS_ALLOWED_ORIGINS: https://arivoliacademy.com,https://srirajasupermart.com
APP_SESSION_IDLE_TIMEOUT: 2h
APP_SESSION_COOKIE_SECURE: true
```

**Quick deploy:**

```bash
docker build -t asia-south1-docker.pkg.dev/arivoli-academy/arivoli-services/arivoli-orchestration-service:latest .
docker push asia-south1-docker.pkg.dev/arivoli-academy/arivoli-services/arivoli-orchestration-service:latest

gcloud run deploy arivoli-orchestrator-service \
  --project=arivoli-academy \
  --region=asia-south1 \
  --image=asia-south1-docker.pkg.dev/arivoli-academy/arivoli-services/arivoli-orchestration-service:latest \
  --env-vars-file=env/env.gcp.prod.yaml \
  --set-secrets=JWT_SECRET=arivoli-jwt-secret:latest \
  --allow-unauthenticated \
  --port=8500
```

### Front door (production)

- Firebase Hosting rewrites `/app-api/**` → Cloud Run orchestrator
- Session cookie **must** be named `__session` (Firebase strips other cookies)
- Production idle timeout: **1h**, `Secure=true`

Per-service deploy details:

- [Auth deploy/GCP.md](../arivoli-auth-service/deploy/GCP.md)
- [User deploy/GCP.md](../arivoli-user-service/deploy/GCP.md)
- [Ecommerce deploy/GCP.md](../arivoli-ecommerce-service/deploy/GCP.md)

---

## Sample curl

```bash
# Setup check
curl http://localhost:8500/app-api/v1/setup-required

# Sign in
curl -X POST http://localhost:8500/app-api/v1/signin \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"admin@example.com","password":"your-password"}'

# Storefront products (via orchestration)
curl http://localhost:8500/app-api/ecommerce/v1/products
```

---

## License

Apache License 2.0
