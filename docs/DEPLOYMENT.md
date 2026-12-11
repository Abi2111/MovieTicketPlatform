# Deployment guide – Docker, Docker Compose, Render, Kubernetes

> **Render does not run Kubernetes.** Render deploys Docker containers described by a `render.yaml` *Blueprint*.
> So this repo ships both: a **Render Blueprint** (`render.yaml`) and **Kubernetes manifests** (`k8s/`) for any real cluster (GKE, EKS, AKS, DigitalOcean, k3s, minikube, kind …).
> Both use the same Docker images.

## What was added
| Path | Purpose |
|---|---|
| `Dockerfile` (root, pick with `SERVICE=`), `*/Dockerfile` (8 services), `frontend/Dockerfile` | Multi-stage images: Maven build → slim JRE 21 (non-root, small-heap JVM flags); React build → nginx |
| `frontend/nginx.conf.template` | Serves the SPA and proxies `/api/**` to the gateway (same-origin, no CORS) |
| `docker-compose.yml`, `.env.example` | One-command local/single-host deployment with health-check ordering |
| `render.yaml` | Render Blueprint: 8 private services + 1 public frontend, secrets/addresses wired automatically |
| `k8s/base`, `k8s/overlays/registry`, `k8s/optional` | Kustomize manifests (Deployments, Services, probes, limits, security context), registry overlay, Ingress, HPA |
| `.github/workflows/docker-images.yml` | Builds & pushes all images to GHCR on a `v*` tag |
| `scripts/build-images.sh` | Builds (and optionally pushes / loads into kind) all images |
| `application-container.yml` (common-lib + gateway) | **`container` profile**: Eureka off, services found by DNS name (`<SERVICE>_ADDR` env overrides); health probes on |
| `server.port: ${PORT:90xx}` | Honours the `PORT` that platforms like Render inject |

The Eureka discovery-server is **not deployed** in containers – Docker/Kubernetes/Render DNS replaces it (the `container` profile switches Spring Cloud to plain service names).
Locally (IntelliJ / `run-all`) nothing changes: Eureka is still used.

## Important limitations (read before deploying)
* **Data is in-memory H2** (as before). Every restart/redeploy re-seeds the demo data and loses users, bookings and chat logs. That is also why every stateful service runs **exactly 1 replica** (`replicas: 1`, `strategy: Recreate` in Kubernetes). The only parts you can scale are the **gateway** and the **frontend**.
  For real use, switch the services to PostgreSQL (Render Postgres / a managed DB) – a good next step.
* Not tested on a live Docker/Kubernetes/Render environment by me – the YAML was validated for syntax and cross-references only. Expect to adjust small things on the first deploy (see Troubleshooting).
* Memory: each Spring Boot service needs roughly 300–450 MB. A 512 MB Render *Starter* instance is tight; if a service keeps restarting (out of memory), change its `plan` to `standard` (2 GB).

---
## 1. Docker Compose (local or a single VM)
```bash
cp .env.example .env          # set JWT_SECRET (and optionally LLM_API_KEY for the AI chatbot)
docker compose up --build     # first build takes several minutes (8 Maven builds)
```
Open **http://localhost:3000** (API gateway also on http://localhost:9090). Needs ~4 GB RAM available to Docker.
Logs: `docker compose logs -f booking-service` · Stop: `docker compose down`.

## 2. Render
Cost (Render's published pricing, check the current page): private services have **no free plan** – *Starter* is about **$7 / month** each (512 MB, 0.5 CPU, never sleeps).
This stack = 8 private services ≈ **$56 / month**, plus the frontend on the **free** web plan (sleeps after 15 idle minutes, ~1 min to wake – set `plan: starter` to keep it awake).

1. Push this repository to GitHub (the Blueprint must be named `render.yaml` and be in the repo root).
2. Render Dashboard → **New → Blueprint** → select the repo → *Apply*. Render builds 9 Docker images (expect 15–25 minutes the first time).
3. When asked, enter `LLM_API_KEY` for **cinebook-chatbot-service** (free key from https://console.groq.com) – or leave it empty for the rule-based bot.
4. Open the URL of **cinebook-frontend** (`https://cinebook-frontend-xxxx.onrender.com`). Login: `user@movies.com` / `User@123`, admin: `admin@movies.com` / `Admin@123`.

How the wiring works: `cinebook-api-gateway` generates `JWT_SECRET` once; every other service copies it (`fromService … envVarKey`). Each service gets the private-network address of the services it calls
(`MOVIE_SERVICE_ADDR` …) from `fromService … hostport`. The public frontend proxies `/api/**` to the private gateway. All services are in the **Singapore** region (private networking requires one region) – change `region:` if you prefer another.
Change a variable later in *Dashboard → service → Environment*. Redeploying a service resets its in-memory data.

### 2b. Render without the Blueprint (manual "New Web/Private Service" form)
Use the single root `Dockerfile` and pick the service with an environment variable:

| Field | Value (same for every service) |
|---|---|
| Language | Docker |
| Root Directory | *(leave empty)* |
| Dockerfile Path | `Dockerfile` |
| Docker Build Context Directory | *(leave empty)* |
| Environment variable `SERVICE` | `auth-service`, `movie-service`, `theater-service`, `show-service`, `booking-service`, `notification-service`, `chatbot-service`, `api-gateway`, or `frontend` |

Service types: the 8 backends are **Private Services** (Starter); `frontend` is a **Web Service** (Free is fine). Same **region** for all.
Then add the runtime variables from the table below (all backends: `SPRING_PROFILES_ACTIVE=container`, the same `JWT_SECRET`, `APP_TIMEZONE=Asia/Kolkata`;
callers also need `<SERVICE>_ADDR` = the target's internal `host:port` shown in the Render dashboard; frontend needs `API_HOSTPORT` = the gateway's internal `host:port`).
Create order: notification, movie, theater, auth → show, booking → chatbot → gateway → frontend.

## 3. Kubernetes
### 3a. Local cluster with kind (or minikube)
```bash
kind create cluster --name cinebook
KIND=1 ./scripts/build-images.sh                 # builds cinebook/<svc>:1.3.0 and loads them into kind
kubectl apply -f k8s/base/namespace.yaml
kubectl -n cinebook create secret generic cinebook-secrets \
  --from-literal=JWT_SECRET="$(openssl rand -hex 32)" \
  --from-literal=LLM_API_KEY=""                  # optional: your free Groq key
kubectl apply -k k8s/base
kubectl -n cinebook get pods -w                  # wait until all are Ready (a few minutes)
kubectl -n cinebook port-forward svc/frontend 3000:80   # -> http://localhost:3000
```
(minikube: `minikube image load cinebook/<svc>:1.3.0` for each image, or build inside `eval $(minikube docker-env)`.)

### 3b. Real cluster (GKE / EKS / AKS / DOKS …)
1. Push images: either `REGISTRY=ghcr.io/<you> PUSH=1 ./scripts/build-images.sh`, or push a tag (`git tag v1.3.0 && git push --tags`) and let `.github/workflows/docker-images.yml` publish to GHCR (make the packages public or add an `imagePullSecret`).
2. Edit `REGISTRY` in `k8s/overlays/registry/kustomization.yaml`.
3. Create the namespace + secret as above, then `kubectl apply -k k8s/overlays/registry`.
4. Expose it: edit the host in `k8s/optional/ingress.yaml` and `kubectl apply -f k8s/optional/ingress.yaml` (needs an ingress controller + DNS/TLS), or change the `frontend` Service to `type: LoadBalancer`.
5. Optional autoscaling for gateway/frontend only: `kubectl apply -f k8s/optional/hpa.yaml` (needs metrics-server).

Useful: `kubectl -n cinebook logs deploy/booking-service` · `kubectl -n cinebook rollout restart deploy/api-gateway` · `kubectl -n cinebook describe pod <pod>`.

## Environment variables
| Variable | Used by | Meaning |
|---|---|---|
| `SPRING_PROFILES_ACTIVE=container` | all backends | DNS-based discovery, no Eureka (set in the images) |
| `JWT_SECRET` | all backends | HS256 signing key – **must be identical everywhere**, ≥ 32 chars |
| `LLM_API_KEY`, `LLM_MODEL`, `LLM_BASE_URL` | chatbot-service | Free OpenAI-compatible LLM (empty key = rule-based bot) |
| `APP_TIMEZONE` | all backends | Business timezone (default `Asia/Kolkata`) |
| `<SERVICE>_ADDR` (e.g. `MOVIE_SERVICE_ADDR=movie-service:9002`) | callers | Override where a service lives |
| `PORT` | all | Listen port (injected by Render; defaults per service otherwise) |
| `API_HOSTPORT` | frontend | `host:port` of the gateway for the nginx proxy |

## Troubleshooting
* **Pod/container restarts, `OOMKilled` / "Out of memory"** → raise the memory limit (K8s `limits.memory`, Render plan).
* **`Connection refused` / 503 between services** → check `<SERVICE>_ADDR` and that the target is Ready; on Render all services must be in the same region.
* **Frontend shows errors / blank data** → `curl <frontend-url>/api/movies`; if 502, the gateway isn't ready (nginx started before it). Wait or restart the frontend.
* **401 everywhere after a deploy** → `JWT_SECRET` differs between services (K8s: one secret; Render: copied from the gateway; compose: one `.env`).
* **Render build fails on Maven/Docker** → open the service's *Events/Logs*; builds run `mvn -pl <module> -am package` from the repo root.
* **Data disappears** → expected with in-memory H2 (see limitations).
