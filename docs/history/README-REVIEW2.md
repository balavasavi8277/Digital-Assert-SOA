# Digital Asset Management – Review 2 Updated Project

This package builds on the Review 1 microservices project and adds Review 2 hardening, integration checks, automated tests and demonstration material.

## 1. Active microservices

| Module | Port | Responsibility |
|---|---:|---|
| `eureka-server` | 8761 | Service registry and discovery |
| `user-service` | 8001 | Registration, login, JWT and user APIs |
| `asset-service` | 8002 | Asset CRUD APIs |
| `gateway-service` | 8000 | Central routing, CORS and gateway health |

`gateway-service` is the active API Gateway. The old duplicate `api-gateway` starter project has been removed from this Review 2 package to avoid importing the wrong project.

## 2. Review 2 improvements included

### Microservice implementation, discovery and configuration
- Eureka server and Eureka clients remain configured.
- Service instances prefer IP registration and refresh registry data periodically.
- Gateway routes use Eureka load-balanced service IDs (`lb://USER-SERVICE`, `lb://ASSET-SERVICE`).
- Gateway connection and response timeouts are configured.
- Actuator health/info endpoints are exposed for operational checks.

### JWT authentication and authorization
- Login issues a signed JWT containing username, role, issued-at and expiration claims.
- JWT parsing validates the signature and expiry.
- Public registration always creates the `USER` role; clients cannot self-assign `ADMIN`.
- USER and ADMIN access rules are enforced by Spring Security in each protected service.
- Missing/invalid authentication and insufficient permissions return JSON 401/403 responses.
- Passwords are stored using BCrypt.
- Both services must use the same `JWT_SECRET`.

### API Gateway and integration
- `/api/auth/**` and `/api/users/**` route to User Service.
- `/api/assets/**` routes to Asset Service.
- CORS allows local frontend origins `localhost:3000` and `localhost:5173` by default. Configure `CORS_ALLOWED_ORIGINS` for other origins.
- Gateway exposes `/actuator/health`.

### Automated testing
- JUnit 5 and AssertJ unit tests for user and asset service logic.
- Spring Boot + MockMvc integration tests for registration, login, JWT-protected APIs, role restrictions, validation and CRUD.
- Gateway configuration integration test checks route targets and timeout configuration.
- H2 is used only for automated tests; local application runtime still uses PostgreSQL.
- GitHub Actions workflow runs Maven tests for the four active services.

## 3. Prerequisites

- JDK 21
- Maven 3.9+
- PostgreSQL 14+
- REST Client extension in VS Code (optional, for manual API demonstrations)

Create the database:
```sql
CREATE DATABASE digital_asset_db;
```

Set environment variables before running the applications. Do not commit real passwords or production secrets:
```text
DB_URL=jdbc:postgresql://localhost:5432/digital_asset_db
DB_USERNAME=postgres
DB_PASSWORD=your_postgres_password
JWT_SECRET=replace_with_a_long_random_secret_at_least_32_bytes
EUREKA_URL=http://localhost:8761/eureka/
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

Set the same `JWT_SECRET` in User Service and Asset Service. The included fallback secret is for local demonstration only; replace it for your environment.

## 4. Import into Spring Tool Suite

Import these four Maven projects:
- `eureka-server`
- `user-service`
- `asset-service`
- `gateway-service`

Do not import any old `api-gateway` project. It is not part of this package.

## 5. Start order

Run each application as **Run As → Spring Boot App** in this order:
1. Eureka Server
2. User Service
3. Asset Service
4. Gateway Service

Check:
- Eureka dashboard: `http://localhost:8761`
- Gateway health: `http://localhost:8000/actuator/health`

Eureka should list `USER-SERVICE`, `ASSET-SERVICE` and `GATEWAY-SERVICE`.

## 6. Run automated tests

From each module directory:
```bash
mvn clean test
```

Run for all modules:
```bash
cd eureka-server && mvn clean test
cd ../user-service && mvn clean test
cd ../asset-service && mvn clean test
cd ../gateway-service && mvn clean test
```

In STS: right-click each project → **Run As → Maven test**.

The tests use an in-memory H2 database and do not require the local PostgreSQL database or a running Eureka server. If a test fails in your environment, read the first `Caused by` section in the Maven console before changing application code.

## 7. Manual REST Client demonstration

Open `review2-api-tests.http` in VS Code with the REST Client extension. Execute requests in order:
1. Register a USER.
2. Login and copy the JWT.
3. Read users/assets with USER token.
4. Confirm USER cannot create/update/delete protected records (expect 403).
5. Promote a separate account to ADMIN using the trusted PostgreSQL admin connection.
6. Login again as ADMIN and test CRUD.
7. Test invalid token (401), validation (400) and missing record (404).

User registration JSON:
```json
{"username":"student1","password":"Student@123"}
```
User create/update JSON:
```json
{"username":"student2","password":"Student@123"}
```
Asset JSON:
```json
{
  "name":"Laptop Design",
  "description":"Product design source files",
  "assetType":"DESIGN",
  "owner":"student1",
  "licenseType":"INTERNAL",
  "price":2500.0,
  "status":"ACTIVE"
}
```

Public registration always creates USER. To create an administrator for a local demo, use a trusted database administrator connection:
```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'admin_username';
```
Then login again to obtain a token with the ADMIN role. Never expose database credentials or JWT tokens in screenshots.

## 8. API access matrix

| Method | Endpoint | USER | ADMIN |
|---|---|---:|---:|
| POST | `/api/auth/register` | Public | Public |
| POST | `/api/auth/login` | Public | Public |
| GET | `/api/users` and `/api/users/{id}` | Yes | Yes |
| POST | `/api/users` | No | Yes |
| PUT / DELETE | `/api/users/{id}` | No | Yes |
| GET | `/api/assets` and `/api/assets/{id}` | Yes | Yes |
| POST / PUT / DELETE | `/api/assets/**` | No | Yes |

## 9. Review 2 evidence to capture

- Eureka dashboard with all three clients registered.
- Gateway health endpoint returning `UP`.
- REST Client successful registration and login; hide the JWT in submitted screenshots.
- USER token: read succeeds; write operations return 403.
- ADMIN token: create, read, update and delete succeed.
- Invalid/expired token returns 401.
- Validation error returns 400; missing record returns 404.
- Maven test output showing tests passed in all four modules.
- PostgreSQL `users` and `assets` table evidence.
- GitHub repository with actual source commits, feature branches, test results and README.

Important: this ZIP includes source changes and a GitHub Actions workflow, but it cannot create your real GitHub remote history, prove team-member contributions, or generate test results on your machine. Push the project to your team's repository and run the tests before claiming the rubric is fully demonstrated.
