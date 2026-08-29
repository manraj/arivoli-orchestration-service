# GCP Cloud Run Deployment — arivoli-orchestration-service

Public BFF for login UI and academic-ui. No database. Calls auth + user over HTTPS Feign.

Deploy using:

- `SPRING_PROFILES_ACTIVE=gcp`
- `APP_ENV=dev|qa|uat|prod`
- env file from `env/env.gcp.<stage>.yaml`
- container port **8500** (same as local; do not change)

Context path: `/app-api`  
Health: `GET /app-api/actuator/health`  
Browser base: `https://arivoliacademy.com/app-api` (via Load Balancer / Firebase rewrite)

## How orchestration reaches auth and user on Cloud Run

Yes — each Cloud Run service has its **own HTTPS URL**. Docker Compose names like `http://arivoli-auth-service:8082` do **not** work on Cloud Run.

```
Browser / Firebase
        │
        ▼
https://arivoliacademy.com/app-api   →  arivoli-orchestrator-service  (:8500)
                                              │
                    AUTH_SERVICE_URL ─────────┼──► https://arivoli-auth-service-….run.app  (:8082)
                    USER_SERVICE_URL ─────────┼──► https://arivoli-user-service-….run.app  (:8083)
                    ECOMMERCE_SERVICE_URL ────┴──► https://arivoli-ecommerce-service-….run.app  (:8084)
```

Set in `env/env.gcp.<stage>.yaml` **after** auth, user, and ecommerce are deployed:

```yaml
AUTH_SERVICE_URL: "https://arivoli-auth-service-xxxxx-as.a.run.app"
USER_SERVICE_URL: "https://arivoli-user-service-yyyyy-as.a.run.app"
ECOMMERCE_SERVICE_URL: "https://arivoli-ecommerce-service-zzzzz-as.a.run.app"
```

Rules:

- Use the Cloud Run **origin only** (scheme + host). Do **not** append `/api/auth`, `/api/user`, or `/api/ecommerce`.
- Feign clients add those context paths themselves.
- Keep container ports 8082 / 8083 / 8084 / 8500 as today; Cloud Run maps external HTTPS → container `--port`.

Recommended deploy order: **auth → user → ecommerce → orchestrator**.

Cloud Run service id is **`arivoli-orchestrator-service`** (note: *orchestrator*, not *orchestration*).
The git repo / image name may still use `arivoli-orchestration-service`.

## Prerequisites

- Auth and user (and ecommerce) already deployed; copy their `status.url` values
- Shared JWT secret `arivoli-jwt-secret` in Secret Manager
- Artifact Registry: `arivoli-services`

## 1. Build and push image

From this repository root:

```bash
gcloud auth configure-docker asia-south1-docker.pkg.dev

docker build -t asia-south1-docker.pkg.dev/arivoli-academy/arivoli-services/arivoli-orchestration-service:latest .
docker push asia-south1-docker.pkg.dev/arivoli-academy/arivoli-services/arivoli-orchestration-service:latest
```

## 2. Update env file with service URLs

Edit `env/env.gcp.prod.yaml` and replace the placeholder URLs with the real Cloud Run URLs from:

```bash
gcloud run services describe arivoli-auth-service --project=arivoli-academy --region=asia-south1 --format='value(status.url)'
gcloud run services describe arivoli-user-service --project=arivoli-academy --region=asia-south1 --format='value(status.url)'
gcloud run services describe arivoli-ecommerce-service --project=arivoli-academy --region=asia-south1 --format='value(status.url)'
```

## 3. Deploy to Cloud Run

```bash
gcloud run deploy arivoli-orchestrator-service \
  --project=arivoli-academy \
  --region=asia-south1 \
  --platform=managed \
  --image=asia-south1-docker.pkg.dev/arivoli-academy/arivoli-services/arivoli-orchestration-service:latest \
  --env-vars-file=env/env.gcp.prod.yaml \
  --set-secrets=JWT_SECRET=arivoli-jwt-secret:latest \
  --allow-unauthenticated \
  --port=8500 \
  --memory=512Mi \
  --cpu=1 \
  --min-instances=0 \
  --max-instances=5
```

Do **not** set `PORT` in the env file. Cloud Run injects it from `--port=8500`.

No `--add-cloudsql-instances` (orchestration has no DB).

## 4. Verify

```bash
ORCH_URL=$(gcloud run services describe arivoli-orchestrator-service \
  --project=arivoli-academy --region=asia-south1 --format='value(status.url)')

curl "$ORCH_URL/app-api/actuator/health"
curl "$ORCH_URL/app-api/v1/setup-required"
```

## 5. Front door (`arivoliacademy.com/app-api`)

Firebase Hosting (academic-ui `firebase.json`) rewrites `/app-api/**` to Cloud Run service
`arivoli-orchestrator-service` in `asia-south1` (same pattern as `/user/**` → `academy-backend`).

After changing the rewrite, redeploy hosting:

```bash
cd academic-ui
npm run deploy:hosting
# or: firebase deploy --only hosting
```

Session cookie `__session` is set for the browser site (`arivoliacademy.com`) with:

- idle timeout **2h** (production)
- `Secure=true`, `HttpOnly=true`, `SameSite=Lax`
- name **must** be `__session` because Firebase Hosting strips all other cookies before Cloud Run

## IAM

Orchestration needs Secret Manager access for `JWT_SECRET` (same SA binding pattern as auth/user).

## Production session defaults

| Setting | Value |
|---------|-------|
| `APP_SESSION_IDLE_TIMEOUT` | `2h` |
| `APP_SESSION_COOKIE_SECURE` | `true` |
| `APP_CORS_ALLOWED_ORIGINS` | `https://srirajasupermart.com,https://arivoliacademy.com` |
