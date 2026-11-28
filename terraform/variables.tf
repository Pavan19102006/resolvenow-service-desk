variable "aws_region" {
  description = "The AWS region to deploy ResolveNow Service Desk infrastructure into"
  type        = string
  default     = "us-east-1"
}

variable "environment" {
  description = "Deployment environment name (e.g., dev, staging, prod)"
  type        = string
  default     = "production"
}

variable "project_name" {
  description = "Project name prefix used for resource naming"
  type        = string
  default     = "resolvenow-service-desk"
}

variable "vpc_cidr" {
  description = "CIDR block for the ResolveNow VPC"
  type        = string
  default     = "10.0.0.0/16"
}

variable "public_subnets" {
  description = "Public subnet CIDR blocks for Load Balancers and Gateway ingress"
  type        = list(string)
  default     = ["10.0.1.0/24", "10.0.2.0/24"]
}

variable "private_subnets" {
  description = "Private subnet CIDR blocks for ECS Fargate microservices and RDS"
  type        = list(string)
  default     = ["10.0.10.0/24", "10.0.11.0/24"]
}

variable "availability_zones" {
  description = "Availability zones for high-availability multi-AZ deployment"
  type        = list(string)
  default     = ["us-east-1a", "us-east-1b"]
}

variable "db_name" {
  description = "PostgreSQL Database name"
  type        = string
  default     = "resolvenow"
}

variable "db_username" {
  description = "PostgreSQL Master Username"
  type        = string
  default     = "resolvenow_admin"
  sensitive   = true
}

variable "db_password" {
  description = "PostgreSQL Master Password"
  type        = string
  default     = "ResolveNowSecure2026!"
  sensitive   = true
}

variable "db_instance_class" {
  description = "RDS instance class"
  type        = string
  default     = "db.t4g.micro"
}

variable "container_cpu" {
  description = "Fargate container CPU units (1024 = 1 vCPU)"
  type        = number
  default     = 512
}

variable "container_memory" {
  description = "Fargate container Memory in MiB"
  type        = number
  default     = 1024
}

variable "desired_count" {
  description = "Desired number of task instances per microservice"
  type        = number
  default     = 1
}
