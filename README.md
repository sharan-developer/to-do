# Premium To-Do App using React.js and Spring Boot  

React + Tailwind frontend, Spring Boot 3 + MySQL backend, JWT auth.

**Status**

- Phase 1, backend: complete.
- Phase 2, frontend foundation: complete (sign-in and registration, protected routes, API client, light/dark theme saved to your account, responsive sidebar, toasts, modal and confirm dialog, Settings page).
- Phase 3, task views, and phase 4, calendar and charts: not built yet. Their sidebar pages currently show a placeholder.

None of this has been compiled or run. The frontend JSX was syntax-checked only. Expect to fix a few small issues on first run.

## Run the backend

Requirements: Java 25 (LTS)+, Maven 3.9+, Docker (for MySQL).

```bash
cp .env.example .env          # then edit every value
docker compose --env-file .env up -d        # starts MySQL on :3306

cd backend
set -a; source ../.env; set +a              # export env vars to this shell
mvn spring-boot:run                         # API on http://localhost:8080
```

Tables are created automatically (`DDL_AUTO=update`). Use `validate` plus Flyway in production.

## Run the frontend

Requirements: Node 18+.

```bash
cd frontend
cp .env.example .env      # defaults work for local development
npm install
npm run dev               # http://localhost:5173
```

In development Vite proxies `/api` to `http://localhost:8080`, so no CORS setup is needed. Start the backend first, then open the app and create an account.

## Configuration (environment variables)

| Variable | Required | Purpose |
|---|---|---|
| `DB_USERNAME`, `DB_PASSWORD` | yes | MySQL credentials |
| `DB_URL` | no | defaults to `jdbc:mysql://localhost:3306/todo_app?...` |
| `JWT_SECRET` | yes | 32+ chars; app refuses to start otherwise |
| `JWT_EXPIRATION_MS` | no | default 24h |
| `CORS_ALLOWED_ORIGINS` | no | comma-separated, default `http://localhost:5173` |

## API

All routes except `/api/auth/**` need `Authorization: Bearer <token>`. Every query is scoped to the signed-in user.

| Method | Path | Notes |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | returns `{ token, user }` |
| GET | `/api/users/me` | current user |
| PUT | `/api/users/me/preferences` | `{ "theme": "light" \| "dark" \| "system" }` |
| GET | `/api/tasks` | `view` (all, today, upcoming, completed, important, overdue, pending), `search`, `priority`, `categoryId`, `tagId`, `dueFrom`, `dueTo`, `sortBy` (createdAt, dueDate, priority, title), `direction`, `today` |
| POST / PUT / DELETE | `/api/tasks`, `/api/tasks/{id}` | 201 / 200 / 204 |
| PATCH | `/api/tasks/{id}/toggle-complete`, `/toggle-important` | |
| GET | `/api/stats?days=7&today=YYYY-MM-DD` | dashboard counts, daily chart data, recent and due-today tasks |
| GET/POST/PUT/DELETE | `/api/categories` | deleting keeps tasks, uncategorized |
| GET/DELETE | `/api/tags` | tags are created from the `tags` array on a task |

The optional `today` parameter lets the browser send its local date, so "today" and "overdue" follow the user's time zone rather than the server's.

Task body example:

```json
{ "title": "Ship v1", "description": "", "priority": "HIGH", "dueDate": "2026-12-05",
  "reminderAt": "2026-12-05T09:00:00", "important": true, "categoryId": 1, "tags": ["launch"] }
```

Errors are JSON: `{ timestamp, status, error, message, fieldErrors? }`.

## Not included yet

Login rate limiting, automated tests, refresh tokens, and the frontend.
