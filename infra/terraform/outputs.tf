output "public_ip" {
  description = "Public IP address of the server."
  value       = aws_eip.app.public_ip
}

output "app_url" {
  description = "Deployment URL (web UI and API gateway). Available about 8-12 minutes after apply while images build."
  value       = "http://${aws_eip.app.public_ip}"
}

output "health_url" {
  description = "Gateway health check URL."
  value       = "http://${aws_eip.app.public_ip}/actuator/health"
}

output "instance_id" {
  description = "EC2 instance ID."
  value       = aws_instance.app.id
}
