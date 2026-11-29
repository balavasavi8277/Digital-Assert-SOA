# Testing

Run `mvn clean test` in each module. No PostgreSQL or Eureka is needed (H2 in memory, Eureka disabled in tests).
Reports are written to `target/surefire-reports/`. The same commands run automatically in GitHub Actions.

| Module | Test class | Type | What it checks |
|---|---|---|---|
| user-service | `UserServiceUnitTest` | Unit | BCrypt, USER role, duplicate username, missing user |
| user-service | `UserServiceLookupUnitTest` | Unit | find by username, 404 |
| user-service | `AdminBootstrapRunnerTest` | Unit | admin created with encoded password; skipped for empty/short/duplicate |
| user-service | `JwtServiceTest` | Unit | claims, tampered token, expired token |
| user-service | `UserServiceIntegrationTest` | Integration | register/login, JWT, USER vs ADMIN, validation, duplicates |
| user-service | `UserLookupIntegrationTest` | Integration | `/by-username` 200/404/401, bootstrap admin at startup |
| user-service | `UserServiceApplicationTests` | Context | application starts |
| asset-service | `AssetServiceUnitTest` | Unit | create, update all fields, 404 |
| asset-service | `AssetInsightsServiceUnitTest` | Unit | search validation and sorting, statistics, owner portfolio |
| asset-service | `UserDirectoryClientTest` | Unit | VERIFIED / NOT_FOUND / UNAVAILABLE, JWT forwarded (mock HTTP server) |
| asset-service | `AssetJwtServiceTest` | Unit | signature, role, expiry |
| asset-service | `AssetServiceIntegrationTest` | Integration | full CRUD, role rules, invalid token, validation, 404 |
| asset-service | `AssetInsightsIntegrationTest` | Integration | search filters, sorting, stats, owner check, 400/401, health not blocked |
| asset-service | `AssetServiceApplicationTests` | Context | application starts |
| gateway-service | `GatewayConfigurationIntegrationTest` | Integration | route targets, timeouts |
| gateway-service | `GatewayStaticUiTest` | Integration | web UI is served by the gateway |
| gateway-service / eureka-server | `*ApplicationTests` | Context | application starts |

Total: about 59 tests across the four modules.

## End-to-end check
`./scripts/smoke-test.sh` runs against a live system (compose or AWS) and checks: health, register, login USER and ADMIN,
403 for USER writes, ADMIN create, read, search, invalid range 400, statistics, owner check through Eureka,
401 without token, 404 for unknown id, delete.
