# Pulumi — AWS ECS deployment

Provisions a full stack on AWS using TypeScript:

- **VPC** (2 AZs, public + private subnets, single NAT)
- **ECR** repos for backend & frontend; images built from local Dockerfiles and pushed automatically
- **RDS PostgreSQL 16** (`db.t4g.micro`, private subnets)
- **ECS Fargate Cluster** with two services:
  - `backend` (Tomcat container, port 8080) — reachable via ALB on `/api/*`
  - `frontend` (nginx container, port 80)  — default ALB target
- **Application Load Balancer** (public, HTTP)

## Prerequisites
- Pulumi CLI, Node.js 20+
- AWS credentials configured (`aws configure` or `AWS_PROFILE`)
- Docker daemon running (Pulumi builds the images locally)

## Setup
```bash
cd infra
npm install

# create stack (once)
pulumi stack init dev

# set secrets
pulumi config set --secret dbPassword <strong-password>
pulumi config set --secret jwtSecret  <random-256-bit-string>

# choose region (optional, default: eu-central-1)
pulumi config set aws:region eu-central-1
```

## Deploy
```bash
pulumi up
```
On success, Pulumi prints the ALB `url` — open it in a browser.

## Tear down
```bash
pulumi destroy
```

## Cost notice
This stack uses paid AWS resources (NAT Gateway, ALB, RDS, Fargate). Destroy when you're done.
