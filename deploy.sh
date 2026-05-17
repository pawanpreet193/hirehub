#!/usr/bin/env bash
set -euo pipefail

: "${AWS_REGION:?AWS_REGION is required}"
: "${ECR_REPOSITORY:?ECR_REPOSITORY is required}"
: "${EC2_HOST:?EC2_HOST is required}"
: "${EC2_USER:=ec2-user}"

IMAGE_TAG="${IMAGE_TAG:-$(date +%Y%m%d%H%M%S)}"
IMAGE_URI="${ECR_REPOSITORY}:${IMAGE_TAG}"

mvn -q -DskipTests package
aws ecr get-login-password --region "$AWS_REGION" | docker login --username AWS --password-stdin "${ECR_REPOSITORY%/*}"
docker build -t "$IMAGE_URI" .
docker push "$IMAGE_URI"

ssh "${EC2_USER}@${EC2_HOST}" "docker pull '$IMAGE_URI' && docker stop hirehub || true && docker rm hirehub || true && docker run -d --name hirehub --restart unless-stopped -p 8080:8080 --env-file /etc/hirehub.env '$IMAGE_URI'"
