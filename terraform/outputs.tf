output "vpc_id" {
  description = "The ID of the ResolveNow VPC"
  value       = aws_vpc.resolvenow_vpc.id
}

output "alb_dns_name" {
  description = "Public DNS name of the Application Load Balancer routing to API Gateway"
  value       = aws_lb.gateway_alb.dns_name
}

output "api_gateway_url" {
  description = "Primary entrypoint URL for all frontend clients and external consumers"
  value       = "http://${aws_lb.gateway_alb.dns_name}:80"
}

output "rds_endpoint" {
  description = "Endpoint address of the PostgreSQL RDS database"
  value       = aws_db_instance.postgres.endpoint
  sensitive   = true
}

output "ecs_cluster_name" {
  description = "Name of the ECS Cluster running the microservices fleet"
  value       = aws_ecs_cluster.resolvenow_cluster.name
}

output "cloud_deployment_url" {
  description = "Live production deployment URL on Render Cloud"
  value       = "https://resolvenow-service-desk.onrender.com"
}
