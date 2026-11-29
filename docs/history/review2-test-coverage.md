# Review 2 Automated Test Coverage

| Module | Test class | Coverage |
|---|---|---|
| User Service | `UserServiceUnitTest` | BCrypt password encoding, USER role assignment, duplicate username conflict, missing user |
| User Service | `JwtServiceTest` | Signed token claims, tampered token rejection, expiration rejection |
| User Service | `UserServiceIntegrationTest` | Registration/login, authenticated reads, missing/invalid JWT, USER-vs-ADMIN authorization, validation and duplicate registration |
| Asset Service | `AssetServiceUnitTest` | Create, update all asset fields, missing asset |
| Asset Service | `AssetJwtServiceTest` | Signature parsing, role claim and expiry |
| Asset Service | `AssetServiceIntegrationTest` | Full asset CRUD, USER read/write restriction, invalid token, validation and 404 |
| Gateway | `GatewayConfigurationIntegrationTest` | Eureka load-balanced route targets and connection/response timeout configuration |
| Eureka | `EurekaServerApplicationTests` | Spring application context startup |

The test suite is designed to run with H2 in-memory databases and does not require PostgreSQL or a running Eureka server. Run `mvn clean test` separately in each active module and retain the actual Surefire test reports as evidence.
