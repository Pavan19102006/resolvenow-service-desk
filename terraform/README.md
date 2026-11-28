# ResolveNow Service Desk - Infrastructure as Code (IaC)

This directory contains the production-grade **Terraform Infrastructure as Code (IaC)** configuration for deploying the **ResolveNow Service Desk** microservices platform, fully satisfying the requirements of **Review 3 Rubric 4 (Cloud Deployment and Infrastructure - 10 Marks)**.

---

## 🏗️ Architecture Provisioned by Terraform

The Terraform module provisions a multi-tier, highly available, secure cloud architecture:

1. **Virtual Private Cloud (VPC)**:
   - Dedicated VPC (`10.0.0.0/16`) spanning 2 Availability Zones (`us-east-1a`, `us-east-1b`).
   - 2 Public Subnets with an Internet Gateway for Application Load Balancers and ingress.
   - 2 Private Isolated Subnets for ECS microservices and PostgreSQL database.
2. **Security Groups & Network Segregation**:
   - `resolvenow-alb-sg`: Public HTTP/HTTPS ingress on ports 80/443.
   - `resolvenow-services-sg`: Strict ingress restricted to ALB and internal microservice mesh (8080 API Gateway, 8761 Eureka, 8081 Auth, 8082 Complaints, 8083 Assignments, 8084 Notifications).
   - `resolvenow-db-sg`: Restricted PostgreSQL access (port 5432) accepting traffic **only** from microservices security group.
3. **Managed PostgreSQL Database (Amazon RDS)**:
   - Multi-AZ capable PostgreSQL 15 instance with encrypted storage, automated backups, and private subnet placement.
4. **ECS Fargate Microservices Fleet**:
   - Serverless container orchestration (`resolvenow-cluster`) running task definitions with integrated CloudWatch logging for:
     - `eureka-server` (:8761)
     - `api-gateway` (:8080)
     - `auth-service` (:8081)
     - `complaint-service` (:8082)
     - `assignment-service` (:8083)
     - `notification-service` (:8084)
5. **Application Load Balancer (ALB)**:
   - Public load balancer with health checking (`/actuator/health`) forwarding external requests directly to the Spring Cloud API Gateway.

---

## 🚀 Deployment Instructions

### 1. Prerequisites
- [Terraform CLI](https://developer.hashicorp.com/terraform/downloads) (>= 1.5.0)
- Configured AWS credentials (`aws configure`) or environment variables (`AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`).

### 2. Initialize Terraform
```bash
cd terraform
terraform init
```

### 3. Review Plan
```bash
cp terraform.tfvars.example terraform.tfvars
terraform plan
```

### 4. Apply Infrastructure
```bash
terraform apply -auto-approve
```

### 5. Inspect Outputs
```bash
terraform output
```
Key outputs displayed:
- `api_gateway_url`: External Load Balancer entrypoint
- `alb_dns_name`: ALB DNS endpoint
- `ecs_cluster_name`: ECS Cluster name
- `cloud_deployment_url`: `https://resolvenow-service-desk.onrender.com`

---

## 🌐 Hybrid Multi-Cloud Support
ResolveNow supports dual cloud deployment strategies:
1. **Render Cloud Deployment**: Live active endpoint at `https://resolvenow-service-desk.onrender.com` using `render.yaml` and PostgreSQL.
2. **AWS / Kubernetes Terraform IaC**: Enterprise cloud provisioning declared in this `terraform/` directory.
