# Final Review rubric → evidence

Rubric: *Complete Implementation, Deployment & Demonstration* (top band = 10 marks).

## 1. Complete project implementation and functionality
| Top-band requirement | Evidence |
|---|---|
| Complete end-to-end application, modular architecture | 4 independent Spring Boot services + gateway + web UI (`gateway-service/src/main/resources/static/index.html`) |
| Fully functional business features | Asset CRUD, users, JWT login, roles, search, statistics, owner check |
| Proper database integration | Spring Data JPA + PostgreSQL (`users`, `assets`); H2 only for tests |
| Successful execution of all major workflows | `scripts/smoke-test.sh` runs register → login → CRUD → search → stats → owner check → delete |

## 2. New feature development and integration
**Asset Insights** (search/filter, statistics, owner verification). It is domain-relevant, integrated with the existing
microservices (Asset Service → Eureka → User Service with the caller's JWT), validated by 33+ tests in asset-service and
demonstrated end to end in the web UI and by the smoke test. Code: `AssetInsightsService`, `AssetInsightsController`,
`UserDirectoryClient`, `UserController#byUsername`.

## 3. Code quality, testing and validation
- Layers: controller → service → repository; DTO records; constructor injection; no duplicated logic.
- Validation: Bean Validation on requests, explicit checks on search parameters (negative price, min > max, sort allow-list).
- Exception handling: JSON errors for 400/401/403/404, malformed JSON and bad parameter types.
- Tests: ~59 unit and integration tests (see [TESTING.md](TESTING.md)); CI runs them on every push.

## 4. Cloud deployment and infrastructure
| Top-band requirement | Evidence |
|---|---|
| Docker | One multi-stage `Dockerfile` per service (non-root, health check) + `docker-compose.yml` |
| Terraform / IaC | `infra/terraform` (VPC lookup, security group, EC2, Elastic IP, outputs) |
| Properly configured infrastructure | IMDSv2, encrypted disk, only port 80 open, secrets as sensitive variables with validation |
| Working, accessible deployment URL | `terraform output app_url` (fill in below after you deploy) |

**Deployment URL:** `http://__________  (add after terraform apply)`

## 5. Technical demonstration, GitHub and individual viva
| Top-band requirement | Evidence / what you must do |
|---|---|
| Accessible GitHub repository | Push this folder to a public repository; keep commits small and per feature (branches + pull requests) |
| Updated repository + deployment URL | Put both links here and in README |
| Complete documentation | README, ARCHITECTURE, API, TESTING, DEPLOYMENT in this repository |
| Individual contributions | Fill [CONTRIBUTIONS.md](CONTRIBUTIONS.md) with your real work and commits |
| Strong technical understanding | Practise with [VIVA-GUIDE.md](VIVA-GUIDE.md) |

## Demo script (about 5 minutes)
1. `docker compose ps` (all healthy) and the Eureka dashboard with 3 clients.
2. Open the deployment URL, register, log in as USER → add button hidden, read works.
3. Log in as admin → add, edit, delete an asset; show 403 for USER with the `.http` file.
4. Search with filters; show the statistics cards.
5. Owner check: VERIFIED for a registered user, NOT_FOUND for an unknown name.
6. Stop `user-service` (`docker compose stop user-service`) → owner check shows UNAVAILABLE, the rest still works.
7. Show GitHub Actions run (tests, Docker build, Terraform validate) and `terraform output`.
