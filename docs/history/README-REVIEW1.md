# Digital Asset Management – Review 1 Updated Project

## Architecture
- `eureka-server` – service registry (8761)
- `gateway-service` – Spring Cloud Gateway (8000)
- `user-service` – registration/login and user CRUD (8001)
- `asset-service` – asset CRUD (8002)
- `api-gateway` – older unused starter project retained from the supplied ZIP; use `gateway-service` as the active gateway.

All active services use Eureka registration/discovery. Gateway routes `/api/auth/**`, `/api/users/**`, and `/api/assets/**` to the registered services.

## Requirements
- JDK 21
- Maven 3.9+
- PostgreSQL 14+
- Database: `digital_asset_db`

Create the database in PostgreSQL:
```sql
CREATE DATABASE digital_asset_db;
```
Configure environment variables before starting services (defaults are for local development):
```text
DB_URL=jdbc:postgresql://localhost:5432/digital_asset_db
DB_USERNAME=postgres
DB_PASSWORD=your_postgres_password
JWT_SECRET=replace_with_a_long_random_secret_at_least_32_bytes
EUREKA_URL=http://localhost:8761/eureka/
```
Set the same `JWT_SECRET` in both user-service and asset-service. Never use the sample default secret in a deployed environment. Change the DB password default or provide `DB_PASSWORD`.

## Start order
Open a terminal in each project folder and run `mvn spring-boot:run` in this order:
1. `eureka-server`
2. `user-service`
3. `asset-service`
4. `gateway-service`

Open `http://localhost:8761` to view Eureka. The gateway base URL is `http://localhost:8000`.

## API quick test (Postman)
1. Register: `POST /api/auth/register`, JSON `{ "username":"student1", "password":"Student@123" }`
2. Login: `POST /api/auth/login`, same JSON. Copy `token` from response.
3. Send `Authorization: Bearer <token>` on protected requests.
4. Read user/assets as USER. Asset create/update/delete and user administration endpoints require ADMIN.

Asset create example:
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

## Create an administrator safely
Public registration always creates `USER`; clients cannot self-assign ADMIN. After registering an account, promote it using a trusted database administrator connection:
```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'admin_username';
```
Log in again after promotion to receive a JWT containing `ROLE_ADMIN`.

## REST endpoints
| Method | Endpoint | Purpose | Access |
|---|---|---|---|
| POST | `/api/auth/register` | Register | Public |
| POST | `/api/auth/login` | Get JWT | Public |
| GET | `/api/users` / `/api/users/{id}` | Read users | USER, ADMIN |
| PUT, DELETE | `/api/users/{id}` | Manage users | ADMIN |
| GET | `/api/assets` / `/api/assets/{id}` | Read assets | USER, ADMIN |
| POST | `/api/assets` | Create asset | ADMIN |
| PUT | `/api/assets/{id}` | Update asset | ADMIN |
| DELETE | `/api/assets/{id}` | Delete asset | ADMIN |

Validation errors return HTTP 400, missing records return HTTP 404, duplicate usernames return HTTP 409, unauthenticated/invalid JWT requests return HTTP 401, and insufficient role requests return HTTP 403.

## Review 1 evidence checklist
- Eureka dashboard showing `USER-SERVICE`, `ASSET-SERVICE`, and `GATEWAY-SERVICE` as registered.
- Postman screenshots for register/login and all four CRUD methods.
- Show USER token denied for write operations and ADMIN token allowed.
- PostgreSQL screenshots of `users` and `assets` tables.
- For team coordination, create named Git branches and meaningful commits per member; this ZIP cannot create genuine individual contributions or remote GitHub history on behalf of the team.

## Git workflow example
```bash
git checkout -b feature/jwt-role-security
# implement and test
git add .
git commit -m "Add JWT authentication and role authorization"
git checkout develop
git merge feature/jwt-role-security
```
