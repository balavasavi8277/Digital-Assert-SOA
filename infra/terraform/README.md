# Terraform – AWS deployment

Creates one EC2 instance (Amazon Linux 2023) with Docker, an Elastic IP and a security group.
At first boot the instance clones your GitHub repository and runs `docker compose up -d --build`,
which starts PostgreSQL, Eureka, User Service, Asset Service and the Gateway (with the web UI) on port 80.

```bash
cd infra/terraform
cp terraform.tfvars.example terraform.tfvars   # edit repo_url and the passwords
terraform init
terraform validate
terraform plan
terraform apply
```

Outputs `app_url` and `health_url`. The first build takes about 8 to 12 minutes; follow it with
`sudo tail -f /var/log/user-data.log` over SSH (set `ssh_allowed_cidrs` and `key_name`) or wait until
`health_url` returns `{"status":"UP"}`.

Remove everything when you are done (stops the AWS charges):

```bash
terraform destroy
```

Notes
- The repository must be public (or change the clone URL to include a deploy token).
- Secrets are passed through `user_data` and stored in Terraform state; keep `terraform.tfvars` and the state file private. For production use AWS Secrets Manager.
- Only port 80 is open to the internet. The Eureka dashboard is bound to the server's loopback address.
