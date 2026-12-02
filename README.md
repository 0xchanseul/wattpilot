# WattPilot

[![CI](https://github.com/0xchanseul/wattpilot/actions/workflows/ci.yml/badge.svg)](https://github.com/0xchanseul/wattpilot/actions/workflows/ci.yml)

WattPilot is an EV charging schedule optimizer. It reads hourly Norwegian electricity prices, finds
the cheapest continuous charging window for your car, books it, and shows how much you saved.

> **Charging is simulated.** WattPilot never controls a real vehicle. Reservations are executed by a
> mock charger; only the electricity prices (and the optional Smartcar telemetry, see below) come
> from real services.

**Live:** https://www.wattpilot.dev

## Try the demo

No sign-up is needed. Open the live site and press **Try the demo** on the login page. You get a
temporary account that already has EVs and a charging history, so every page has data to look at.

What you can explore:

- **Dashboard:** savings so far and today's cheapest hours.
- **Charging flow:** pick an EV, preview up to three cheapest candidate windows, and confirm one.
- **History and Savings:** past sessions, monthly savings, and savings by weekday and hour of day.
- **Vehicle telemetry:** one demo EV is linked to a Smartcar simulator vehicle, so its live battery
  level, range and plug status are shown on the EV page.

Good to know:

- Demo accounts are temporary and are deleted automatically after about a day.
- The demo EVs cannot be edited or deleted.
- Charging results are simulated. The telemetry comes from a Smartcar simulator vehicle, not a real
  car. Electricity prices are real.

## Features

- Sign-up, login and profile (name and default price area), with refresh-token rotation.
- EV registration, with presets for about 30 popular models in Norway.
- Hourly day-ahead prices for the Norwegian price areas, collected daily from
  [Hva koster strømmen](https://www.hvakosterstrommen.no).
- Optimal charging window calculation: the cheapest continuous window that meets the energy need.
- Preview-then-confirm reservations, re-checked against the latest prices on confirm.
- Mock charging driven by a scheduler, including occasional simulated failures.
- Charging history and realized savings compared with charging immediately.
- Read-only vehicle telemetry through [Smartcar](https://smartcar.com), shown separately from the
  simulated charging.

The scope of each version is in [`docs/mvp-scope.md`](docs/mvp-scope.md).

## Tech stack

| Area | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring Data JPA, Spring Security with JWT, Flyway, springdoc-openapi |
| Database | PostgreSQL |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS, shadcn/ui, TanStack Query, React Router, Recharts |
| Testing | JUnit 5, Mockito, Testcontainers |
| Delivery | Docker, GitHub Actions (CI and manual deploy), Azure VM with nginx |

## Architecture

WattPilot is a modular monolith: one Spring Boot application with a layered package structure per
domain (`auth`, `ev`, `electricity`, `charging`, `scheduler`, `history`, `dashboard`, `integration`).

![Architecture](docs/images/architecture.png)

Design documents:

- [`docs/service-overview.md`](docs/service-overview.md) and [`docs/user-flow.md`](docs/user-flow.md): what the service does
- [`docs/tech-stack-architecture.md`](docs/tech-stack-architecture.md): architecture and package structure
- [`docs/database.dbml`](docs/database.dbml) and [`docs/openapi.yaml`](docs/openapi.yaml): data model and REST API contract
- [`docs/charging-execution-states.md`](docs/charging-execution-states.md): charging execution states and failure handling
- [`docs/deployment.md`](docs/deployment.md): environments, CI/CD, backups and monitoring

## Run locally

Requirements: Java 21, Node.js, and Docker.

1. Create the environment file and set a database password and a JWT secret (see the comments inside):

   ```bash
   cp .env.example .env
   ```

2. Start PostgreSQL:

   ```bash
   docker compose --env-file .env -f docker/postgres/docker-compose.yml up -d
   ```

3. Start the backend (port 8081). Flyway creates the schema on startup:

   ```bash
   cd backend
   ./gradlew bootRun
   ```

4. Start the frontend:

   ```bash
   cd frontend
   cp .env.example .env
   npm install
   npm run dev
   ```

5. Optional: load real electricity prices into the local database. Price collection is off by
   default locally, so the price pages are empty until you do this.

   ```bash
   python backend/scripts/seed_electricity_prices.py
   ```

Run the backend tests with `./gradlew test` (Testcontainers needs Docker). The frontend checks are
`npm run lint` and `npm run build`.

The Smartcar integration and the demo login are off by default and need extra configuration; see
the comments in `.env.example` and [`docs/deployment.md`](docs/deployment.md).

## License

[MIT](LICENSE)
