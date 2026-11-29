variable "aws_region" {
  description = "AWS region to deploy into."
  type        = string
  default     = "ap-south-1"
}

variable "project_name" {
  description = "Name prefix for all created resources."
  type        = string
  default     = "digital-asset-mgmt"
}

variable "instance_type" {
  description = "EC2 instance size. t3.medium (4 GB RAM) is needed to run PostgreSQL and four Spring Boot services."
  type        = string
  default     = "t3.medium"
}

variable "repo_url" {
  description = "HTTPS URL of the public GitHub repository that contains docker-compose.yml."
  type        = string
}

variable "repo_branch" {
  description = "Git branch to deploy."
  type        = string
  default     = "main"
}

variable "project_subdir" {
  description = "Folder inside the repository that holds docker-compose.yml. Leave empty if it is in the repository root."
  type        = string
  default     = ""
}

variable "db_password" {
  description = "PostgreSQL password (letters, digits, @ _ . - only; at least 8 characters)."
  type        = string
  sensitive   = true

  validation {
    condition     = can(regex("^[A-Za-z0-9@_.-]{8,}$", var.db_password))
    error_message = "db_password must be at least 8 characters and use only letters, digits and @ _ . -"
  }
}

variable "jwt_secret" {
  description = "Shared JWT signing secret (at least 32 characters; letters, digits, @ _ . - only)."
  type        = string
  sensitive   = true

  validation {
    condition     = can(regex("^[A-Za-z0-9@_.-]{32,}$", var.jwt_secret))
    error_message = "jwt_secret must be at least 32 characters and use only letters, digits and @ _ . -"
  }
}

variable "admin_username" {
  description = "Username of the first administrator created by user-service."
  type        = string
  default     = "admin"
}

variable "admin_password" {
  description = "Password of the first administrator (at least 8 characters; letters, digits, @ _ . - only)."
  type        = string
  sensitive   = true

  validation {
    condition     = can(regex("^[A-Za-z0-9@_.-]{8,}$", var.admin_password))
    error_message = "admin_password must be at least 8 characters and use only letters, digits and @ _ . -"
  }
}

variable "ssh_allowed_cidrs" {
  description = "CIDR blocks allowed to SSH to the server. Empty list disables SSH."
  type        = list(string)
  default     = []
}

variable "key_name" {
  description = "Name of an existing EC2 key pair for SSH access (optional)."
  type        = string
  default     = null
}
