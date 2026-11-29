# API reference

Base URL (through the gateway): `http://localhost:8000`. Send `Authorization: Bearer <jwt>` on every call except register/login.
Errors are JSON: `{"status":400,"error":"Bad Request","message":"..."}`.

| Method | Path | USER | ADMIN | Notes |
|---|---|:-:|:-:|---|
| POST | `/api/auth/register` | public | public | Body `{username, password}`; creates USER; 409 if exists |
| POST | `/api/auth/login` | public | public | Returns `{"token": "..."}` |
| GET | `/api/users`, `/api/users/{id}` | yes | yes | |
| GET | `/api/users/by-username/{username}` | yes | yes | 404 if unknown. **Used by Asset Service** |
| POST/PUT/DELETE | `/api/users[/{id}]` | no | yes | |
| GET | `/api/assets`, `/api/assets/{id}` | yes | yes | |
| POST/PUT/DELETE | `/api/assets[/{id}]` | no | yes | 201 / 200 / 204 |
| GET | `/api/assets/search` | yes | yes | **New** – filters below |
| GET | `/api/assets/stats` | yes | yes | **New** – dashboard numbers |
| GET | `/api/assets/owner/{username}` | yes | yes | **New** – owner verified via User Service |
| GET | `/actuator/health` | public | public | Gateway, user-service, asset-service |

## Asset body
```json
{"name":"Laptop Design","description":"Product design source files","assetType":"DESIGN",
 "owner":"student1","licenseType":"INTERNAL","price":2500.0,"status":"ACTIVE"}
```
`name`, `assetType`, `owner`, `price` (>= 0) and `status` are required.

## Search parameters (all optional, combined with AND)
| Parameter | Meaning |
|---|---|
| `keyword` | Part of name or description (ignores case) |
| `assetType`, `status`, `owner` | Exact match, ignores case |
| `minPrice`, `maxPrice` | Price range, must be >= 0 and min <= max |
| `sortBy` | `id` (default), `name`, `price`, `assetType`, `status`, `owner` |
| `direction` | `asc` (default) or `desc` |

Invalid values return **400**. Example: `/api/assets/search?keyword=logo&minPrice=50&sortBy=price&direction=desc`

## Statistics response
```json
{"totalAssets":3,"totalValue":1050.0,"averagePrice":350.0,
 "countByStatus":{"ACTIVE":2,"ARCHIVED":1},"countByType":{"DESIGN":1,"VIDEO":1,"DOCUMENT":1},
 "valueByOwner":{"MEGHANA":1000.0,"RAVI":50.0},"mostValuableAsset":{"id":2,"name":"Promo Video","price":900.0}}
```

## Owner portfolio response
```json
{"owner":"student1","ownerStatus":"VERIFIED","assetCount":2,"totalValue":1000.0,"assets":[ ... ]}
```
`ownerStatus`: `VERIFIED` (registered user), `NOT_FOUND` (no such user), `UNAVAILABLE` (User Service unreachable).
