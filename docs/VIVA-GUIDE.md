# Viva guide – short answers

**1. What does your project do?**
It manages digital assets. Users register and log in, read assets; admins create, update and delete them. It is split into
four services (Eureka, User, Asset, Gateway) and runs in Docker, also on AWS.

**2. Why microservices?** Each service has one job, can be changed and scaled alone, and a failure in one does not stop the others.

**3. What is Eureka?** A registry. Services register their address; others find them by name (`USER-SERVICE`), so no fixed IPs.

**4. What does the gateway do?** One entry point. Routes `/api/auth` and `/api/users` to User Service and `/api/assets` to Asset Service with load balancing (`lb://`). It also serves the web UI.

**5. How does JWT security work?** Login checks the BCrypt password and returns a signed token (username, role, expiry).
The client sends it as `Authorization: Bearer`. Each service checks the signature with the same secret and the role (USER read, ADMIN write). No sessions.

**6. 401 vs 403?** 401 = not logged in / bad token. 403 = logged in but role not allowed.

**7. Why can public registration not create ADMIN?** Otherwise anyone could make themselves admin. The first admin comes from environment variables at startup.

**8. What is your new feature?** Asset Insights: search and filters, statistics, and an owner check where Asset Service calls User Service.

**9. How does the owner check call another service?** `UserDirectoryClient` uses a `@LoadBalanced RestClient` to call `http://USER-SERVICE/api/users/by-username/{name}` and forwards the JWT. Eureka resolves the real address.

**10. What if User Service is down?** The client catches the error and returns `UNAVAILABLE`; the asset data is still returned (graceful degradation).

**11. How is search built?** With JPA `Specification`: one predicate per filter that is present, combined with AND. Sorting is limited to an allow-list of fields.

**12. What validation do you do?** Bean Validation (`@NotBlank`, `@PositiveOrZero`, sizes) on requests; search checks negative price, min > max, invalid sort/direction → 400 JSON.

**13. How did you test?** Unit tests with Mockito, integration tests with MockMvc + H2 (no PostgreSQL needed), HTTP mock server for the client, a smoke script for the running system, CI on every push.

**14. Why H2 for tests but PostgreSQL in production?** H2 is fast and needs no setup. Tests run anywhere (CI). Production uses PostgreSQL. (Earlier error: H2 was only in `dependencyManagement`, so it was not on the classpath.)

**15. Explain the Dockerfile.** Multi-stage: first stage (Maven + JDK) builds the jar; second stage (JRE only) runs it as non-root user with a health check. Small and safe.

**16. Why docker-compose?** Starts the whole system with one command: Postgres, Eureka, services, gateway; `depends_on` with health checks controls the start order.

**17. What does Terraform do here?** Infrastructure as code. It creates a security group, EC2 server and Elastic IP. `user_data` installs Docker, clones the repo and runs compose. `terraform destroy` removes everything.

**18. How are secrets handled?** Environment variables / sensitive Terraform variables; `.env` and `*.tfvars` are git-ignored. For production AWS Secrets Manager would be better.

**19. What are the limits of your deployment?** Single EC2 server (no auto scaling), HTTP only (no TLS), secrets pass through user_data. Improvements: ECS/Fargate + RDS, ALB with HTTPS, Secrets Manager.

**20. What was your own contribution?** (Answer from your [CONTRIBUTIONS.md](CONTRIBUTIONS.md); know every file you committed.)
