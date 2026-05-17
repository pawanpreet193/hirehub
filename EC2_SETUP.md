# HireHub EC2 Setup Notes

Required IAM permissions:

- ECR: pull the application image.
- S3: `s3:GetObject`, `s3:PutObject`, `s3:DeleteObject` on the private HireHub bucket.
- SES: `ses:SendEmail`, `ses:SendRawEmail`.
- Secrets Manager: read database, Redis, JWT, and AWS configuration secrets.

Runtime requirements:

- Docker installed and running.
- `/etc/hirehub.env` containing production environment variables.
- Security group allowing inbound `8080` only from the load balancer or trusted network.
