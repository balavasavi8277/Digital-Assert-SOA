# System architecture

```mermaid
flowchart TD
    C[Postman / Client] --> G[API Gateway :8000]
    G -->|lb://USER-SERVICE| U[User Service :8001]
    G -->|lb://ASSET-SERVICE| A[Asset Service :8002]
    U --> DB[(PostgreSQL: digital_asset_db)]
    A --> DB
    U -. register / discover .-> E[Eureka :8761]
    A -. register / discover .-> E
    G -. register / discover .-> E
```

The gateway resolves service IDs through Eureka. User Service issues signed JWTs. Asset Service verifies the signature using the same externally configured `JWT_SECRET`; its write endpoints require the ADMIN role claim.
