# Deployment guide

## 1. Local with Docker Compose
Needs Docker Desktop (Compose v2).
```bash
cp .env.example .env            # set DB_PASSWORD, JWT_SECRET, ADMIN_PASSWORD
docker compose up --build -d
docker compose ps               # all services should become "healthy"
./scripts/smoke-test.sh         # prints PASS for every check
```
Open `http://localhost:8000`. Logs: `docker compose logs -f asset-service`.
Use only letters, digits and `@ _ . -` in the values of `.env`.

## 2. AWS with Terraform
Needs: AWS account, AWS CLI configured (`aws configure`), Terraform >= 1.5, and the project pushed to a **public** GitHub repository.

```bash
cd infra/terraform
cp terraform.tfvars.example terraform.tfvars    # set repo_url, passwords
terraform init
terraform validate
terraform plan
terraform apply                                  # type yes
```
Outputs:
- `app_url` – the deployment URL (web UI + API), e.g. `http://13.x.x.x`
- `health_url` – returns `{"status":"UP"}` when everything runs

The server needs 8 to 12 minutes after `apply` to build the images. Then run the smoke test against it:
```bash
BASE_URL=http://<app_url> ADMIN_USERNAME=admin ADMIN_PASSWORD='<your admin password>' ./scripts/smoke-test.sh
```
**Stop charges when finished:** `terraform destroy`.

What Terraform creates: security group (port 80, optional SSH), EC2 instance (Amazon Linux 2023, encrypted 30 GB disk,
IMDSv2 required), Elastic IP. `user_data` installs Docker and Compose, clones the repository and runs `docker compose up -d --build`.

If the repository is in a sub-folder, set `project_subdir` in `terraform.tfvars`.

## 3. Troubleshooting
| Problem | Fix |
|---|---|
| `Cannot load driver class: org.h2.Driver` in tests | H2 must be in `<dependencies>` (test scope), not only in `<dependencyManagement>` |
| Compose says `Set DB_PASSWORD in .env` | Create `.env` from `.env.example` |
| Service stays `unhealthy` | `docker compose logs <service>`; most often DB password or JWT secret differs |
| Login works but asset calls return 401 | `JWT_SECRET` differs between user-service and asset-service |
| `ownerStatus` is `UNAVAILABLE` | User Service not registered in Eureka yet (check `http://localhost:8761`) or JWT secret mismatch |
| AWS URL not opening | Wait for the build; on the server run `sudo tail -f /var/log/user-data.log` |
| Build killed on the server | Instance too small; use `t3.medium` or bigger |
