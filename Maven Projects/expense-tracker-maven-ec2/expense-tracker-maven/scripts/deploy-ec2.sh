\
#!/usr/bin/env bash
# Build and start the Expense Tracker API and MySQL on EC2.
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_DIR"

if ! command -v docker >/dev/null 2>&1; then
  echo "Docker is not installed. Run scripts/install-docker-ubuntu.sh first."
  exit 1
fi

if [ ! -f .env ]; then
  echo ".env is missing. Create it from .env.example and set strong passwords."
  exit 1
fi

chmod 600 .env
echo "Building and starting Expense Tracker..."
sudo docker compose up --build -d

echo
echo "Container status:"
sudo docker compose ps

echo
echo "Recent application logs:"
sudo docker compose logs --tail=60 app

echo
echo "The API listens on EC2 localhost:8080."
echo "From your laptop, create an SSH tunnel:"
echo "ssh -i YOUR_KEY.pem -L 8080:127.0.0.1:8080 ubuntu@EC2_PUBLIC_IP"
echo "Then browse to http://localhost:8080/swagger-ui.html"
