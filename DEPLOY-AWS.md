# Show Me Butterflies — AWS EC2 Deployment Guide

Everything you need to go from zero to live on a Sunday afternoon.
Replace every `YOUR_*` placeholder with your real values.

---

## What You'll Have When Done

```
Internet  →  EC2 public IP (port 80)
              └─ nginx container (frontend)
                   ├─ serves Angular SPA
                   └─ proxies /api/* → Spring Boot container (port 8080)
                                            └─ talks to PostgreSQL container
```

---

## Prerequisites (your laptop)

- AWS account with permission to create EC2 instances
- AWS CLI installed: https://docs.aws.amazon.com/cli/latest/userguide/install-cliv2.html
- Your project code (this folder) ready to transfer

---

## Part 1 — Create the EC2 Instance (AWS Console)

This part is done in your browser at https://console.aws.amazon.com/ec2

### Step 1.1 — Launch an instance

1. Go to **EC2 → Instances → Launch Instances**
2. Set **Name**: `mo-butterfly`
3. **AMI**: Amazon Linux 2023 (free tier eligible)
4. **Instance type**: `t3.small`
5. **Key pair**: Click **Create new key pair**
   - Name: `mo-butterfly-key`
   - Type: RSA, format: `.pem`
   - Click **Create** — your browser downloads `mo-butterfly-key.pem`
   - **Move it somewhere safe** — you can't re-download it
6. **Network settings** → click **Edit**:
   - VPC: leave as default
   - Auto-assign public IP: **Enable**
   - Under **Firewall (security groups)** → **Create security group**
   - Name: `mo-butterfly-sg`
   - Add these inbound rules:

| Type        | Protocol | Port | Source    | Description              |
|-------------|----------|------|-----------|--------------------------|
| SSH         | TCP      | 22   | My IP     | Your laptop only         |
| HTTP        | TCP      | 80   | 0.0.0.0/0 | Public web traffic       |
| HTTPS       | TCP      | 443  | 0.0.0.0/0 | HTTPS (for future SSL)   |

7. **Storage**: 20 GiB gp3 (default is fine)
8. Click **Launch instance**

### Step 1.2 — Note your public IP

Once the instance is running, copy its **Public IPv4 address** from the console.
This is your `YOUR_EC2_IP` below.

---

## Part 2 — Prepare Your Laptop

Open a terminal in the folder containing this file.

### Step 2.1 — Fix the key file permissions (required by SSH)

```bash
chmod 400 /path/to/mo-butterfly-key.pem
```

### Step 2.2 — Test that you can connect

```bash
ssh -i /path/to/mo-butterfly-key.pem ec2-user@YOUR_EC2_IP
```

You should see a welcome banner. Type `exit` to return to your laptop.

---

## Part 3 — Install Docker on the EC2 Instance

SSH into the instance and run these commands one at a time.

```bash
ssh -i /path/to/mo-butterfly-key.pem ec2-user@YOUR_EC2_IP
```

Once inside:

```bash
# Update all system packages
sudo dnf update -y

# Install Docker
sudo dnf install -y docker

# Start Docker and enable it on boot
sudo systemctl enable --now docker

# Add ec2-user to the docker group (so you can run docker without sudo)
sudo usermod -aG docker ec2-user

# Install Docker Compose plugin
sudo mkdir -p /usr/local/lib/docker/cli-plugins
sudo curl -SL \
  "https://github.com/docker/compose/releases/latest/download/docker-compose-linux-x86_64" \
  -o /usr/local/lib/docker/cli-plugins/docker-compose
sudo chmod +x /usr/local/lib/docker/cli-plugins/docker-compose

# Verify both are installed
docker --version
docker compose version
```

**Important:** Log out and back in so the docker group takes effect:

```bash
exit
ssh -i /path/to/mo-butterfly-key.pem ec2-user@YOUR_EC2_IP
```

---

## Part 4 — Copy the Project to the Server

Back on your **laptop**, run this from inside the `mo-butterfly/` folder:

```bash
# Sync the project folder to the EC2 instance
# This skips node_modules, build artifacts, and local secrets
rsync -avz --progress \
  --exclude='frontend/node_modules' \
  --exclude='frontend/dist' \
  --exclude='backend/target' \
  --exclude='.git' \
  --exclude='.env' \
  -e "ssh -i /path/to/mo-butterfly-key.pem" \
  ./ ec2-user@YOUR_EC2_IP:~/mo-butterfly/
```

This takes a minute or two. When it finishes, your project is on the server.

---

## Part 5 — Configure Environment Variables

SSH back into the server:

```bash
ssh -i /path/to/mo-butterfly-key.pem ec2-user@YOUR_EC2_IP
cd ~/mo-butterfly
```

Create your `.env` file from the example:

```bash
cp .env.example .env
```

Edit it with a text editor (nano is easiest):

```bash
nano .env
```

Set these values — **do not skip the JWT_SECRET**:

```env
DB_USER=butterfly
DB_PASS=pick_a_strong_password_here

# Generate a real secret with:  openssl rand -hex 32
JWT_SECRET=paste_the_output_of_openssl_rand_hex_32_here

JWT_EXPIRATION_MS=86400000
SPRING_PROFILES_ACTIVE=default
```

Save and exit nano: press `Ctrl+O`, then `Enter`, then `Ctrl+X`.

---

## Part 6 — Build and Launch the Stack

Still inside `~/mo-butterfly` on the EC2 instance:

```bash
# Build all images and start everything in the background
# First run takes 5-10 minutes (Maven downloads dependencies, npm installs packages)
docker compose up -d --build
```

Watch the startup logs while you wait:

```bash
docker compose logs -f
```

When you see `Started MoButterflyBackendApplication` in the backend logs,
everything is running. Press `Ctrl+C` to stop following logs.

---

## Part 7 — Verify It's Live

### Check container status

```bash
docker compose ps
```

All three containers (`mo-butterfly-db`, `mo-butterfly-backend`, `mo-butterfly-frontend`)
should show status `healthy` or `running`.

### Check the backend health endpoint

```bash
curl http://localhost:8080/actuator/health
```

Expected output: `{"status":"UP",...}`

### Open the app in your browser

Navigate to:

```
http://YOUR_EC2_IP
```

You should see the Show Me Butterflies login/field guide page.

---

## Part 8 — Useful Operational Commands

```bash
# View logs for a specific service
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f db

# Stop everything (data is preserved in volumes)
docker compose down

# Stop and delete all data (careful — this destroys the database!)
docker compose down -v

# Restart a single service after a code change
docker compose up -d --build backend

# Rebuild and redeploy everything after a code push
docker compose up -d --build

# Check disk usage
docker system df

# Free up unused images and build cache
docker system prune -f
```

---

## Part 9 — Redeploying After Code Changes

From your **laptop**:

```bash
# 1. Push new code to the server
rsync -avz --progress \
  --exclude='frontend/node_modules' \
  --exclude='frontend/dist' \
  --exclude='backend/target' \
  --exclude='.git' \
  --exclude='.env' \
  -e "ssh -i /path/to/mo-butterfly-key.pem" \
  ./ ec2-user@YOUR_EC2_IP:~/mo-butterfly/

# 2. SSH in and rebuild
ssh -i /path/to/mo-butterfly-key.pem ec2-user@YOUR_EC2_IP
cd ~/mo-butterfly
docker compose up -d --build
```

---

## Troubleshooting

**Backend won't start / DB connection refused**
- The backend waits for DB to pass its healthcheck (up to 2 minutes).
- Check: `docker compose logs db` — look for "database system is ready to accept connections"

**Port 80 not reachable from browser**
- Confirm your EC2 security group has inbound port 80 open (Part 1, Step 1.2)
- Confirm the frontend container is running: `docker compose ps`

**`docker compose` not found**
- Make sure you installed the Docker Compose **plugin** (not the standalone `docker-compose` v1)
- The command is `docker compose` (with a space), not `docker-compose`

**Build fails with "no space left on device"**
- Your instance disk is full. Run `docker system prune -f` to free space.
- Or stop the stack with `docker compose down`, delete old images, and try again.

**App shows but API calls fail (401/404)**
- Check nginx is proxying correctly: `docker compose logs frontend`
- Verify `JWT_SECRET` in `.env` is set and the backend restarted after any change

---

## Optional: Add a Domain Name + HTTPS (recommended before going public)

1. Point your domain's A record to `YOUR_EC2_IP`
2. Install Certbot on the EC2 instance and run `certbot --nginx` — or
3. Add an AWS Application Load Balancer with an ACM certificate in front of the EC2 instance (better for production)

---

*Last updated: April 2026*
