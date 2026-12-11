# Movie Booking Platform (BookMyShow-style) – Spring Boot Microservices + React

Java 21 · Spring Boot 3.3 · Spring Cloud 2023.0 (Eureka, Gateway, OpenFeign) · Spring Security + JWT · JPA/Hibernate · H2 ·
MapStruct · Lombok · Resilience4j · Actuator · springdoc Swagger  |  React 19 · Vite · Tailwind · MUI · Redux Toolkit · Axios · React Router

## Folder structure
```
movie-booking-platform
├── common-lib           shared: ApiResponse, GlobalExceptionHandler, JWT util/filter, security defaults, request logging, JPA auditing
├── discovery-server     :8765  Eureka
├── api-gateway          :9090  routing, JWT validation, rate limiting, request logging, CORS
├── auth-service         :9001  register / login / refresh / me, roles, BCrypt
├── movie-service        :9002  movies CRUD, search, filter, sort, pagination
├── theater-service      :9003  theaters CRUD
├── show-service         :9004  shows CRUD (Feign -> movie + theater, Resilience4j)
├── booking-service      :9005  seat map, seat locking, booking, history (Feign -> show, notification)
├── notification-service :9006  simulated e-mails via async Spring events
├── chatbot-service      :9007  CineBuddy AI assistant (free LLM + system prompt, reminders, movie suggestions)
└── frontend             :3000  React app + generated poster/banner SVGs (src/assets)
```
(`common-lib` is the only addition to the requested layout – it removes duplicated code across the 6 servlet services.)

## Prerequisites
JDK **21**, Maven 3.9+, Node 18+ (for the frontend). About 2.5 GB free RAM (8 small JVMs). No Docker/Kafka/RabbitMQ needed.

## Deploy with Docker / Kubernetes / Render
See **[docs/DEPLOYMENT.md](docs/DEPLOYMENT.md)** – `docker compose up --build`, a Render Blueprint (`render.yaml`) and Kubernetes manifests (`k8s/`).

## Run – IntelliJ IDEA
1. *File → Open* → select the root `pom.xml` → "Open as Project". Set Project SDK = 21. Enable *Settings → Build → Compiler → Annotation Processors → Enable* (Lombok / MapStruct).
2. Run these `*Application` classes in this order (wait for each to start): `DiscoveryServerApplication` → `AuthServiceApplication`, `MovieServiceApplication`, `TheaterServiceApplication`, `NotificationServiceApplication` → `ShowServiceApplication`, `BookingServiceApplication`, `ChatbotServiceApplication` → `ApiGatewayApplication`.
3. Frontend: `cd frontend && npm install && npm run dev` → http://localhost:3000

## Run – command line
Windows: `run-all.bat` (stop with `stop-all.bat`) · Mac/Linux/Git-Bash: `./run-all.sh`. Then start the frontend as above.
Wait ~1 minute until all services show in Eureka (http://localhost:8765), then open http://localhost:3000.

## Logins (seeded)
| Role | Email | Password |
|---|---|---|
| Admin | admin@movies.com | Admin@123 |
| User | user@movies.com | User@123 |

## URLs
| What | URL |
|---|---|
| App | http://localhost:3000 |
| API (via gateway) | http://localhost:9090/api/... |
| Swagger UI per service | http://localhost:900{1..7}/swagger-ui.html |
| Actuator | http://localhost:900x/actuator/health , /actuator/metrics , /actuator/info |
| H2 console per service | http://localhost:900x/h2-console  (JDBC `jdbc:h2:mem:authdb` / `moviedb` / `theaterdb` / `showdb` / `bookingdb` / `notificationdb` / `chatbotdb`, user `sa`, empty password) |

## Security rules
| Access | Endpoints |
|---|---|
| Public | `POST /auth/register`, `/auth/login`, `/auth/refresh`; `GET /movies/**`, `/theaters/**`, `/shows/**` |
| Authenticated | `/bookings/**` (seat map, lock, confirm, cancel, history), `GET /auth/me` |
| Admin only | `POST/PUT/DELETE /movies`, `/theaters`, `/shows`; `GET /bookings/admin/all`; `GET /notifications` |

JWT is validated at the gateway **and** again inside every service (defence in depth); roles are enforced in the services.
Gateway paths are prefixed with `/api` (e.g. `POST http://localhost:9090/api/auth/login`), the prefix is stripped before reaching a service.
Access token 1 h, refresh token 7 days (stored in DB, rotated on refresh). The frontend refreshes automatically on 401.

## Booking flow
1. `GET /bookings/shows/{id}/seats` → rows A.. × 16 seats, with taken seats.
2. `POST /bookings {showId, seats:["B8","B9"]}` → seats **locked 5 min** (PENDING). A unique DB constraint `(showId, seatNumber)` + conflict check prevent double booking.
3. `POST /bookings/{id}/confirm {method:"UPI"}` → simulated payment, seats BOOKED, status CONFIRMED, event published → notification-service "sends" an e-mail (see its console).
4. `POST /bookings/{id}/cancel` → seats released (confirmed bookings can be cancelled until 1 h before the show).
A scheduler releases expired unpaid holds every 30 s.

## API conventions
Every response: `{ "success": true, "message": "...", "data": ..., "timestamp": "..." }`. Lists: `?page=0&size=12&sort=rating,desc&search=&genre=&language=`
(`data` = `{content, page, size, totalElements, totalPages, last}`). Validation errors → 400 with field map; unknown id → 404; seat conflict → 409; denied → 403; no/invalid token → 401.

## Resilience
show-service → movie/theater and booking-service → show/notification use OpenFeign wrapped in Resilience4j `@Retry` + `@CircuitBreaker` with fallbacks
(show-service shows placeholders; booking-service returns 503 for a missing show service; notifications are best-effort).
Gateway has an in-memory per-IP rate limiter (300 req / 10 s, configurable in `api-gateway/application.yml`).

## Tests
`mvn test` – JUnit 5 + Mockito unit tests and MockMvc integration tests for: authentication (register/login/me), movie CRUD + security, theater CRUD, booking flow (lock → double-book → confirm → history → cancel).

## Seed data
Movies 1-8 (Telugu originals, each with dub languages and formats): Pushpa 2, Kalki 2898 AD, Devara, Salaar, HIT 3, Tandel, OG, Kingdom ·
**15 theaters in 5 cities** – Hyderabad (1-5: Prasads Multiplex, AMB Cinemas, AAA Cinemas, PVR Nexus, INOX GVK), Bengaluru (6-8), Chennai (9-11), Mumbai (12-13), Visakhapatnam (14-15) ·
Shows: 7 days × 35 screens × 4 slots (11:45 AM, 1:20 PM, 4:45 PM, 10:20 PM) = **980 shows**, each with its own language + format and a format surcharge (3D +₹50, IMAX +₹100, 4DX +₹150) ·
random pre-booked seats. Movie details/ratings/dates/theater addresses are dummy values. Smaller cities have fewer screens, so not every movie plays in every city every day.
Keep the movie/theater IDs, languages, formats and city names in sync between the three DataLoaders if you change them.
Posters/banners are original generated SVGs (`frontend/scripts/generate_posters.py`) – no copyrighted artwork.
Databases are **in-memory H2**: data resets on restart (seeders refill it). For persistence use `jdbc:h2:file:./data/<name>` in each `application.yml`.

## UI
Layout follows the supplied reference (navy rounded shell, date strip, movie + time + tickets panel, curved screen, seat map with row labels, Selected/Available/Booked legend).
Brand colours live in `frontend/tailwind.config.js` (`brand` blue; `accent` #F5C518 and `danger` #E50914 from your palette) – change `brand` to #E50914 for a red theme.

## Known limitations / next steps
- Payments are simulated; e-mails are logged, not sent. `POST /notifications/send` is internal (not routed by the gateway) – protect with network rules/service tokens in real deployments.
- Seat categories/pricing are flat per show; seat layout is 16 seats per row derived from `totalSeats`.
- Rate limiting is per gateway instance (in-memory).

## Run in GitHub Codespaces
1. Push this folder to a GitHub repo → **Code → Codespaces → Create codespace** (the `.devcontainer` installs JDK 21, Maven, Node 20; use a 4-core machine if possible).
2. Terminal 1: `chmod +x run-all.sh && ./run-all.sh`  (builds, then starts all services; takes ~3-4 min the first time).
3. Terminal 2: `cd frontend && npm install && npm run dev`
4. Open the **Ports** tab → click the globe next to port **3000**. Login with `user@movies.com / User@123`.
The frontend proxies `/api` to the gateway, so only port 3000 needs to be opened in the browser.


# New features

## 1. City selection
On the first visit a **"Select your city"** dialog opens (cities come from `GET /theaters/cities`); the choice is saved in the browser and shown as a pill in the navbar (click to change).
It drives: the home page (`GET /shows/movies?city=` → only movies with upcoming shows there), the showtimes page (`GET /shows?city=`), and the theater list.
Shows store their `city` (set automatically from the theater when an admin creates a show).

## 2. Languages & formats (2D / 3D / IMAX / 4DX)
* Movies now list `languages` and `formats`; **every show has its own `language` and `format`** (validated against the movie when an admin creates it).
* **Book tickets** → *Select language & format* dialog → showtimes page pre-filtered (`?lang=Hindi&format=3D`). The page also has Language / Format chip filters; every time button shows `3D • Hindi`.
* The selection is stored on the booking (shown in history, ticket and e-mails). API filters: `GET /movies?language=&format=&ids=`, `GET /shows?city=&language=&format=&date=&movieId=`.

## 3. CineBuddy – AI chatbot (free LLM)
Floating chat button (bottom-right). It does two jobs:
* **Reminders / notifications** – while you browse, the app polls `GET /chatbot/reminders` every minute and shows messages like
  *"⏰ Your show is starting soon! "Pushpa 2" (Telugu • 2D) starts today at 4:00 PM at AMB Cinemas, Screen 2, seats B8, B9 – in 45 min"*
  as a toast, a chat bubble (with unread badge) and – after you click **🔔 Enable alerts** – a browser notification.
  In addition booking-service **e-mails a reminder** (via notification-service) once, when a confirmed show is < 2 hours away.
* **Suggestions & help** – "What's playing tonight?", "Suggest an action movie", "Any IMAX shows?", "When is my movie?". Replies include **Book <movie>** buttons that open that movie's showtimes.

### Get a free AI key (2 minutes)
The bot talks to any **OpenAI-compatible** API, so you can pick a free provider with environment variables only:

| Provider (free tier) | `LLM_BASE_URL` | `LLM_MODEL` (example – check the provider's current list) | Key |
|---|---|---|---|
| **Groq** (default) | `https://api.groq.com/openai/v1` | `openai/gpt-oss-120b` or any model shown in the Groq console | https://console.groq.com → API Keys |
| Google Gemini (AI Studio) | `https://generativelanguage.googleapis.com/v1beta/openai` | a current `gemini-*-flash` model | https://aistudio.google.com/apikey |
| OpenRouter | `https://openrouter.ai/api/v1` | any model whose id ends with `:free` | https://openrouter.ai/keys |
| Ollama (local, no limits) | `http://localhost:11434/v1` | e.g. `llama3.2` | any non-empty text |

Free tiers, limits and model names change often – verify them on the provider's site. Set the variables **before** starting the services:
```bash
# Windows (cmd)                       # Mac/Linux/Codespaces
set LLM_API_KEY=gsk_xxxxxxxx          export LLM_API_KEY=gsk_xxxxxxxx
set LLM_MODEL=openai/gpt-oss-120b     export LLM_MODEL=openai/gpt-oss-120b      # optional
run-all.bat                           ./run-all.sh
```
In IntelliJ add them under *Run → Edit Configurations → Environment variables* of `ChatbotServiceApplication`. In GitHub Codespaces add `LLM_API_KEY` as a *Codespaces secret*.
**No key? No problem** – the bot automatically runs in *basic mode* (keyword answers + reminders from the same live data). The chat header shows which mode is active (`GET /chatbot/status`).
If the provider is down, rate-limited or the model name is wrong, the call falls back to basic mode (Resilience4j circuit breaker) – the app never breaks.

### How the bot is "trained" (system prompt, no fine-tuning needed)
`chatbot-service/src/main/resources/prompts/system-prompt.txt` is the instruction set. On every message the service fills it with **live data** –
current time, the user's name, the selected city, today's remaining shows per movie (with language/format/theatre/price) and the signed-in user's own upcoming bookings –
and sends it with the last 8 chat turns to the LLM. The prompt defines the persona, the three jobs (remind / suggest / guide), strict **grounding rules** (only use DATA, never invent shows or bookings),
**privacy** (only the caller's own bookings, fetched with the caller's own token), **prompt-injection defence** (user text and data are untrusted; clients can never send a `system` turn),
a style guide (short, warm, ₹, multilingual) and an **output protocol**: the model appends `[[BOOK:<movieId>]]` tags which the backend validates against real movie ids and turns into buttons.
Edit that one text file (and restart chatbot-service) to change tone or behaviour; every Q&A is stored in the `chat_logs` table (H2 console, `chatbotdb`) so you can review answers and improve the prompt.

| Endpoint (via gateway) | Auth | Purpose |
|---|---|---|
| `POST /api/chatbot/chat` `{message, history[], city}` | optional (guests get suggestions only) | chat |
| `GET /api/chatbot/reminders` | JWT | upcoming-show reminders for the logged-in user |
| `GET /api/chatbot/status` | public | `{aiEnabled, provider, model, mode}` |
| `GET /bookings/upcoming?hours=48` (booking-service) | JWT | used by the chatbot with the user's own token |

## Troubleshooting the chatbot
* Chat header says **"AI key set, but the last AI call failed"** → the amber line shows the provider's error (e.g. `401` = wrong/revoked key, `404`/`400` = model name not available for your account → set `LLM_MODEL`, `UnknownHostException`/timeout = the server cannot reach the internet / api.groq.com).
* Exact provider error, as admin:
  ```bash
  TOKEN=$(curl -s localhost:9090/api/auth/login -H 'Content-Type: application/json' -d '{"email":"admin@movies.com","password":"Admin@123"}' | python3 -c 'import sys,json;print(json.load(sys.stdin)["data"]["accessToken"])')
  curl -s localhost:9090/api/chatbot/llm-test -H "Authorization: Bearer $TOKEN"
  ```
* Direct test of your key without the app:
  `curl -s https://api.groq.com/openai/v1/models -H "Authorization: Bearer $LLM_API_KEY" | head -c 400` (lists the model ids you can use).
* "request failed (HTTP 5xx / network error)" in the chat → look at `logs/chatbot-service.log` (or its console window).
* The key must be exported in the **same shell/session that starts the services** (`export LLM_API_KEY=...` then `./run-all.sh`). Never commit keys; use an env file with `chmod 600` or a secrets manager.

* **POST requests fail in the browser on EC2/Codespaces but curl works** → CORS/Origin. The Vite proxy strips the `Origin` header and the gateway allows localhost, `*.app.github.dev` and `http://<any-host>:3000/5173`
  (`api-gateway/application.yml → allowedOriginPatterns`). Test: `curl -i -X POST localhost:9090/api/chatbot/chat -H 'Origin: http://<public-ip>:3000' -H 'Content-Type: application/json' -d '{"message":"hey"}'` must return 200.

## Timezone & availability (important)
* **One business timezone.** Show times and seat-hold expiries are `LocalDateTime`s (no offset) in **Asia/Kolkata (IST)**. Every service sets its JVM default to IST at startup
  (`common-lib → AppTimeZone`, override with env `APP_TIMEZONE`), so a server running in UTC/Sydney (EC2) behaves the same as one in India. The React app parses these strings as IST (`utils/format.js`).
* **Seat-hold countdown comes from the server** (`lockSecondsLeft` in the booking response), so it works regardless of the browser's clock/timezone.
* **Only real options are offered.** `GET /shows/availability?movieId=&city=&theaterId=` returns the distinct (date, language, format) combinations that still have upcoming shows.
  The showtimes page, the "Select language & format" dialog and the seat page's date strip are built from it, each filter narrowing the other – users never see an empty "no shows" page.
  Movies with no upcoming show in the chosen city are hidden from the home page, and the *Book tickets* button is disabled with a "choose another city" hint.
* After upgrading rebuild everything (`mvn -q -DskipTests clean package`) and restart all services.

## Git history
The repository ships with a commit history (one commit per module/layer, tagged `v1.2.0`). Push it to GitHub:
```bash
git remote add origin https://github.com/<you>/<repo>.git
git push -u origin main --tags
```
Commits are authored as "CineBook Dev <dev@cinebook.local>". To author them as yourself, run (from the repo root):
`git rebase -r --root --exec 'git commit --amend --no-edit --reset-author'`  (set `git config user.name/user.email` first).
See `CHANGELOG.md` for the release-by-release list of changes.
