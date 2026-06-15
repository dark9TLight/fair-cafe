# Fair Cafe — Point of Sale System

A modern café POS built with **React + TypeScript** (frontend), **Kotlin + Spring Boot 3** (backend), and **MySQL** (database). Fully containerized with Docker.

## Quick Start

### Prerequisites

- [Docker](https://docs.docker.com/get-docker/) & [Docker Compose](https://docs.docker.com/compose/install/)

### Run

```bash
docker compose up -d
```

Open **http://localhost** (or the port configured in `docker-compose.yml`).

### Stop

```bash
docker compose down
```

### Rebuild after code changes

```bash
docker compose build && docker compose up -d
```

## Without Docker

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

Requires MySQL running on `localhost:3306` with database `fair_cafe`.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Opens at **http://localhost:5173** with API proxy to `localhost:8080`.

## Default Users

| Username   | Password    | Role    |
|------------|-------------|---------|
| `admin`    | `admin123`  | ADMIN   |
| `cashier1` | `cashier123`| CASHIER |
| `barista1` | `barista123`| BARISTA |
| `manager`  | `manager123`| MANAGER |

> **Note**: Login is disabled by default — the app opens directly to the POS screen.

## Tech Stack

| Layer       | Technology                    |
|-------------|-------------------------------|
| Frontend    | React 18, TypeScript, Vite, Tailwind CSS, Zustand |
| Backend     | Kotlin, Spring Boot 3, Spring Security, JPA, Flyway, MapStruct |
| Database    | MySQL 8                       |
| Container   | Docker, Docker Compose        |

## Project Structure

```
fair-cafe/
├── frontend/          # React SPA
│   ├── src/
│   │   ├── features/  # POS, Orders, Inventory, Reports
│   │   ├── services/  # API clients
│   │   ├── store/     # Zustand state
│   │   └── components/# Shared UI components
├── backend/           # Spring Boot API
│   └── src/main/kotlin/com/faircafe/
│       ├── controller/# REST endpoints
│       ├── service/   # Business logic
│       ├── repository/# JPA repositories
│       ├── entity/    # JPA entities
│       └── config/    # Security, JWT, CORS
├── database/          # Flyway migrations & seeds
├── docker/            # Dockerfiles & config
└── docker-compose.yml # Service orchestration
```
