# Review 2 Architecture and Integration Notes

```text
                    React / REST Client
                            |
                            v
                    API Gateway :8000
                     /             \
          /api/auth/**, /api/users/**  /api/assets/**
                   |                       |
                   v                       v
             User Service             Asset Service
                :8001                     :8002
                   \                       /
                    \---- Eureka :8761 ---/
                            |
                     PostgreSQL
                  digital_asset_db
```

- Gateway uses `lb://USER-SERVICE` and `lb://ASSET-SERVICE`; Eureka supplies registered service instances.
- User Service issues JWTs. User and Asset services independently validate the signature and expiry using the same configured secret.
- USER can read user and asset records. ADMIN can perform protected write operations.
- Gateway health is available at `/actuator/health`.
- User and Asset service health endpoints are exposed at `/actuator/health`.
- Automated tests use H2 and disable Eureka discovery for deterministic local test execution.
