# Digital Asset Management – Microservices (Final Review)

A Spring Boot microservices system for managing digital assets (designs, documents, videos) with
JWT security, service discovery, an API gateway, a web UI, Docker and Terraform (AWS) deployment.

| Service | Port | Job |
|---|---:|---|
| `eureka-server` | 8761 | Service registry |
| `user-service` | 8001 | Register, login (JWT), user CRUD, user lookup |
| `asset-service` | 8002 | Asset CRUD, **search, statistics, owner check** |
| `gateway-service` | 8000 | Single entry point, routing, **serves the web UI** |
| PostgreSQL | 5432 | `digital_asset_db` (users and assets tables) |

```mermaid
flowchart LR
    B[Browser / REST client] --> G[API Gateway :8000<br/>+ Web UI]
    G -->|/api/auth, /api/users| U[User Service :8001]
    G -->|/api/assets| A[Asset Service :8002]
    A -->|owner check via Eureka| U
    U --> D[(PostgreSQL)]
    A --> D
    G -.register/discover.-> E[Eureka :8761]
    U -.-> E
    A -.-> E
```

## New feature (Final Review): Asset Insights
1. **Search and filter** – `GET /api/assets/search` (keyword, type, status, owner, price range, sort).
2. **Statistics dashboard** – `GET /api/assets/stats` (totals, average, counts by status/type, value by owner, top asset).
3. **Owner check across microservices** – `GET /api/assets/owner/{username}`: Asset Service calls User Service
   (found through Eureka, JWT forwarded) and returns `VERIFIED`, `NOT_FOUND` or `UNAVAILABLE` with the owner's assets.
4. **Web UI** at `http://localhost:8000` – login/register, dashboard, search, admin add/edit/delete, owner check.
5. **First admin bootstrap** – `ADMIN_USERNAME` / `ADMIN_PASSWORD` create an ADMIN at startup (public registration only creates USER).

## Quick start with Docker (recommended)
```bash
cp .env.example .env          # edit passwords and JWT_SECRET
docker compose up --build -d
# wait ~2 minutes, then open http://localhost:8000
./scripts/smoke-test.sh       # automatic end-to-end check
```
Login with the admin from `.env` (default `admin` / `Admin@12345`) to add, edit and delete assets.
Eureka dashboard: `http://localhost:8761`. Stop with `docker compose down` (`-v` also deletes the database).

## Run in Spring Tool Suite (without Docker)
1. Create the database: `CREATE DATABASE digital_asset_db;`
2. Set environment variables (see `.env.example`): `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `EUREKA_URL`,
   optional `ADMIN_USERNAME`, `ADMIN_PASSWORD`. `JWT_SECRET` must be the same in user-service and asset-service.
3. Import the four Maven projects and run in this order: Eureka → User → Asset → Gateway.

## Tests
```bash
cd eureka-server  && mvn clean test
cd ../user-service    && mvn clean test
cd ../asset-service   && mvn clean test
cd ../gateway-service && mvn clean test
```
Tests use H2 in memory, so PostgreSQL and Eureka are not needed. Details: [docs/TESTING.md](docs/TESTING.md).
GitHub Actions (`.github/workflows/ci.yml`) runs the tests, builds the Docker images and validates Terraform.

## Deploy to AWS
`infra/terraform` creates an EC2 server with Elastic IP that runs the same `docker compose` stack on port 80.
Steps: [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md).

## Documentation
| File | Content |
|---|---|
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Design, request flow, security |
| [docs/API.md](docs/API.md) | All endpoints, roles, examples |
| [docs/TESTING.md](docs/TESTING.md) | Test classes and what each checks |
| [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) | Docker, AWS Terraform, troubleshooting |
| [docs/RUBRIC-MAPPING.md](docs/RUBRIC-MAPPING.md) | Final review rubric → evidence in this repository |
| [docs/VIVA-GUIDE.md](docs/VIVA-GUIDE.md) | Likely viva questions with short answers |
| [docs/CONTRIBUTIONS.md](docs/CONTRIBUTIONS.md) | Team member contribution table (fill in) |
| `api-tests.http`, `postman_collection.json` | Manual API demonstration |

## Project structure
```text
eureka-server/  user-service/  asset-service/  gateway-service/   (each: pom.xml, Dockerfile, src/)
docker-compose.yml   .env.example   scripts/smoke-test.sh
infra/terraform/     (AWS: EC2 + Elastic IP + security group)
docs/                .github/workflows/ci.yml
```
"# Digital-Assert-SOA" 
