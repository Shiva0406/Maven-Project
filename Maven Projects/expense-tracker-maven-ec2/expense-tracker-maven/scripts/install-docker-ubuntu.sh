\
#!/usr/bin/env bash
# Install Docker Engine and the Docker Compose plugin on Ubuntu EC2.
set -euo pipefail

if ! grep -qi ubuntu /etc/os-release; then
  echo "This script is intended for Ubuntu."
  exit 1
fi

sudo apt-get update
sudo apt-get install -y ca-certificates curl

# Add Docker's official package-signing key.
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg \
  -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc

# Configure the official Docker apt repository for this Ubuntu release.
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu \
  $(. /etc/os-release && echo "${UBUNTU_CODENAME:-$VERSION_CODENAME}") stable" | \
  sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io \
  docker-buildx-plugin docker-compose-plugin

sudo systemctl enable --now docker

echo
echo "Docker installation completed."
sudo docker --version
sudo docker compose version
sudo systemctl --no-pager --full status docker
