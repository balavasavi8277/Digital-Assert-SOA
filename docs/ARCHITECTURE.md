# Architecture

## Components
- **Gateway (Spring Cloud Gateway)** – only public entry point. Routes use `lb://USER-SERVICE` and `lb://ASSET-SERVICE`
  (load balanced through Eureka). It also serves the static web UI from `static/index.html`.
- **Eureka** – every service registers itself and discovers others by name. No hard-coded host names between services.
- **User Service** – registration, login, BCrypt password hashing, JWT creation, user CRUD, `GET /api/users/by-username/{u}`.
- **Asset Service** – asset CRUD plus the new search, statistics and owner-check endpoints.
- **PostgreSQL** – shared database server (`users` and `assets` tables, created by Hibernate `ddl-auto=update`).

## Request flow: owner check (shows service-to-service integration)
```mermaid
sequenceDiagram
    participant UI as Browser
    participant G as Gateway
    participant A as Asset Service
    participant E as Eureka
    participant U as User Service
    UI->>G: GET /api/assets/owner/student1 (Bearer JWT)
    G->>A: route lb://ASSET-SERVICE
    A->>A: validate JWT, load assets of student1
    A->>E: resolve USER-SERVICE
    A->>U: GET /api/users/by-username/student1 (same JWT)
    U-->>A: 200 (or 404)
    A-->>UI: ownerStatus VERIFIED / NOT_FOUND + assets
```
If User Service is down or rejects the call, Asset Service still answers with `ownerStatus = UNAVAILABLE`
(graceful degradation) instead of failing the whole request.

## Security
- Login returns a signed JWT (HS256) with username, role, issue and expiry time (1 hour).
- Each service validates the JWT itself with the shared `JWT_SECRET` (stateless, no session).
- `USER` can read. `ADMIN` can create, update and delete. Public registration always creates `USER`.
- 401 for missing/invalid token, 403 for missing permission, 400 for validation errors, 404 for missing records – all as JSON.
- Passwords are stored with BCrypt. Secrets come from environment variables, never from the repository.
- The first ADMIN is created from `ADMIN_USERNAME`/`ADMIN_PASSWORD` at startup (skipped when empty or when the user exists).

## Design decisions
| Decision | Reason |
|---|---|
| JPA `Specification` for search | Builds the query only from filters that are present; works the same on PostgreSQL and H2 |
| `sortBy` allow-list | Prevents sorting by arbitrary/internal fields |
| Separate `AssetInsightsService` | Keeps CRUD service unchanged and each class small and testable |
| `@LoadBalanced RestClient` | Calls `http://USER-SERVICE` by name through Eureka |
| Constructor injection everywhere | Easy unit tests with mocks |
| One compose file, one Dockerfile per service | Same stack locally and in the cloud |

## Deployment view (AWS)
```mermaid
flowchart TB
    Internet --> EIP[Elastic IP :80]
    EIP --> G
    subgraph DC[Docker Compose on one EC2 t3.medium]
      G[gateway + web UI] --> U[user-service]
      G --> A[asset-service]
      U --> P[(postgres volume)]
      A --> P
      E[eureka]
    end
```
