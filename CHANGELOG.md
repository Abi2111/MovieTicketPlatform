# Changelog

All notable changes, in the order they were developed. (The git history groups the final code by module/layer; this file is the
authoritative record of what changed in each release.)

## 1.3.0 – containers & deployment
- **Docker:** a single root `Dockerfile` selected with `SERVICE=<name>` (for UIs that only accept "Dockerfile"); Dockerfiles for every service (+ nginx frontend that proxies `/api`), `docker-compose.yml`, `.env.example`, `scripts/build-images.sh`.
- **Config:** new `container` Spring profile (Eureka off, DNS service names, health probes); services honour `$PORT`.
- **Render:** `render.yaml` Blueprint (8 private services + public frontend, shared JWT secret, wired addresses).
- **Kubernetes:** kustomize manifests (`k8s/base`, registry overlay, optional Ingress/HPA), probes, resource limits, non-root security context.
- **CI:** GitHub Actions workflow publishing images to GHCR on `v*` tags. See `docs/DEPLOYMENT.md`.

## 1.2.0 – timezone & availability fixes
- **Fix:** "Seat hold expired" on every checkout. Services now run in one business timezone (Asia/Kolkata, override `APP_TIMEZONE`),
  the React app parses show times as IST, and the hold countdown is computed by the server (`lockSecondsLeft`).
- **Feature:** `GET /shows/availability` – dates, languages and formats that really have upcoming shows. Showtimes page, language/format
  dialog and the seat page date strip only offer real options; movies with no shows in the chosen city are hidden / cannot be booked.

## 1.1.2 – CORS fixes (EC2 / Codespaces)
- Browser POSTs (login, register, chat) failed with 403 behind the Vite proxy. The proxy now strips the `Origin` header and the gateway
  accepts browser origins (`allowedOriginPatterns`). Added `restart-gateway.sh`.

## 1.1.1 – chatbot resilience
- Chat can no longer return an HTTP error: any internal failure falls back to the rule-based answer (and is logged).
- Real provider error shown in the chat header; admin-only `GET /chatbot/llm-test`; widget shows the actual HTTP error.

## 1.1.0 – city, language/format and AI assistant
- **City selection** (first-visit dialog + navbar pill); 15 theaters in 5 cities; movies filtered by city.
- **Languages & formats** (2D/3D/IMAX/4DX): per-movie lists, per-show language/format, selection dialog, filters, stored on bookings and e-mails.
- **CineBuddy chatbot** (`chatbot-service`, port 9007): free OpenAI-compatible LLM (Groq by default), system prompt with live data,
  grounding/privacy/prompt-injection rules, `[[BOOK:id]]` action buttons, rule-based fallback, in-app + e-mail show reminders.

## 1.0.1 – GitHub Codespaces support
- Vite dev-server proxy (`/api` → gateway), dev container (JDK 21, Maven, Node 20).

## 1.0.0 – initial platform
- Microservices: discovery-server, api-gateway, auth, movie, theater, show, booking, notification (+ common-lib).
- JWT auth with refresh tokens, roles, Resilience4j, Swagger, Actuator, MapStruct, in-memory H2 per service, seed data (Telugu movies).
- Seat locking with double-booking protection, booking history, admin CRUD.
- React UI following the supplied reference design (date strip, seat map, tickets panel).
- JUnit 5 / Mockito / MockMvc tests.
