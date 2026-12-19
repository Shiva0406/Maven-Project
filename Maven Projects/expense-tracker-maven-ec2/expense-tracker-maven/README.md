# Expense Tracker REST API – Intermediate Maven Project

A real-world learning project built with **Java 21, Maven, Spring Boot, Spring Data JPA and MySQL**. It demonstrates a layered application, REST API design, validation, exception handling, persistence, automated tests, Docker and CI.   

## 1. Features

- Create, read, update and delete expenses (CRUD).
- Expense categories: `FOOD`, `TRAVEL`, `SHOPPING`, `BILLS`, `HEALTH`, `EDUCATION`, `ENTERTAINMENT`, `OTHER`.
- Search by category and/or date range.
- Pagination and sorting.
- Total expense and category-wise summary.
- DTOs keep API contracts separate from database entities.
- Bean Validation for incoming requests.
- Centralized error responses.
- Swagger UI documentation.
- JUnit 5 + Mockito unit tests and Spring Boot integration test.
- Docker multi-stage build, Docker Compose and GitHub Actions Maven CI.

## 2. Architecture

```text
Client / Postman / Swagger
          |
          v
ExpenseController  -> HTTP endpoints, request validation
          |
          v
ExpenseService     -> business rules and transaction boundary
          |
          v
ExpenseRepository  -> Spring Data JPA queries
          |
          v
Expense Entity     -> Hibernate ORM -> MySQL
```

## 3. Folder structure

```text
expense-tracker-maven/
├── .github/
│   └── workflows/
│       └── maven-ci.yml
├── src/
│   ├── main/
│   │   ├── java/com/example/expensetracker/
│   │   │   ├── ExpenseTrackerApplication.java
│   │   │   ├── controller/
│   │   │   │   └── ExpenseController.java
│   │   │   ├── dto/
│   │   │   │   ├── ExpenseRequest.java
│   │   │   │   ├── ExpenseResponse.java
│   │   │   │   └── ExpenseSummary.java
│   │   │   ├── entity/
│   │   │   │   ├── Expense.java
│   │   │   │   └── ExpenseCategory.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── ResourceNotFoundException.java
│   │   │   ├── repository/
│   │   │   │   └── ExpenseRepository.java
│   │   │   └── service/
│   │   │       └── ExpenseService.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── application-test.yml
│   └── test/
│       └── java/com/example/expensetracker/
│           ├── ExpenseControllerIntegrationTest.java
│           └── service/ExpenseServiceTest.java
├── .dockerignore
├── .env.example
├── .gitignore
├── compose.yaml
├── Dockerfile
├── pom.xml
└── README.md
```

## 4. Prerequisites

Install the following:

| Tool | Version |
|---|---|
| JDK | 21 |
| Apache Maven | 3.9+ |
| Docker Desktop / Docker Engine | Recent stable version |
| Git | Recent stable version |
| Postman (optional) | Recent stable version |

Check installations:

```bash
java -version
javac -version
mvn -version
docker --version
git --version
```

Make sure `java` and `mvn` commands work in the same terminal. This project uses a system Maven installation; Maven Wrapper scripts are not included.

## 5. Run locally with MySQL

### Step 1 – Start MySQL

You can use an existing MySQL 8 server. Create the database and application user:

```sql
CREATE DATABASE expense_db;
CREATE USER 'expense_user'@'%' IDENTIFIED BY 'change_this_password';
GRANT ALL PRIVILEGES ON expense_db.* TO 'expense_user'@'%';
FLUSH PRIVILEGES;
```

### Step 2 – Configure the database

Set environment variables before starting the application.

**Linux / macOS:**

```bash
export DB_URL='jdbc:mysql://localhost:3306/expense_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
export DB_USERNAME='expense_user'
export DB_PASSWORD='change_this_password'
```

**Windows PowerShell:**

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/expense_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME="expense_user"
$env:DB_PASSWORD="change_this_password"
```

### Step 3 – Build and test

Run these commands from the folder containing `pom.xml`:

```bash
mvn clean
mvn validate
mvn compile
mvn test
mvn package
```

One-command verification:

```bash
mvn clean verify
```

The executable JAR is created under:

```text
target/expense-tracker-1.0.0.jar
```

### Step 4 – Start the application

```bash
mvn spring-boot:run
```

Or run the packaged JAR:

```bash
java -jar target/expense-tracker-1.0.0.jar
```

Application base URL: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui.html`

OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## 6. Run with Docker Compose (recommended quick start)

Docker Compose starts MySQL and the API together. Docker Compose does not require a locally installed MySQL server.

```bash
# Create your own environment file.
cp .env.example .env
```

Edit `.env` and replace both example passwords. Then run:

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f app
```

Test the API at `http://localhost:8080`.

Stop containers but keep database data:

```bash
docker compose down
```

Stop containers and delete the database volume (WARNING: this deletes stored expense data):

```bash
docker compose down -v
```

## 7. REST API endpoints

Base path: `/api/v1/expenses`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/expenses` | Create expense |
| GET | `/api/v1/expenses` | List with pagination/sorting |
| GET | `/api/v1/expenses/{id}` | Get one expense |
| PUT | `/api/v1/expenses/{id}` | Update expense |
| DELETE | `/api/v1/expenses/{id}` | Delete expense |
| GET | `/api/v1/expenses/search?category=FOOD` | Filter expenses |
| GET | `/api/v1/expenses/summary` | Total and category summary |

### Create expense – POST

URL:

```text
http://localhost:8080/api/v1/expenses
```

Header:

```text
Content-Type: application/json
```

Body:

```json
{
  "title": "Monthly groceries",
  "description": "Groceries for the family",
  "amount": 2500.50,
  "category": "FOOD",
  "expenseDate": "2026-12-01"
}
```

Expected status: `201 Created`. The response includes the generated `id`.

### Get all expenses – GET

```text
GET http://localhost:8080/api/v1/expenses?page=0&size=10&sortBy=expenseDate&direction=desc
```

### Get expense by ID

```text
GET http://localhost:8080/api/v1/expenses/1
```

### Update expense – PUT

```text
PUT http://localhost:8080/api/v1/expenses/1
```

Send the same JSON structure as the create request, with updated values.

### Delete expense

```text
DELETE http://localhost:8080/api/v1/expenses/1
```

Expected status: `204 No Content`.

### Search by category and date

```text
GET http://localhost:8080/api/v1/expenses/search?category=FOOD
GET http://localhost:8080/api/v1/expenses/search?start=2026-12-01&end=2026-12-31
GET http://localhost:8080/api/v1/expenses/search?category=TRAVEL&start=2026-12-01&end=2026-12-31
```

### Summary

```text
GET http://localhost:8080/api/v1/expenses/summary
```

## 8. Important Maven commands – practice these

| Command | What it does |
|---|---|
| `mvn validate` | Checks project structure and POM |
| `mvn compile` | Compiles main source code |
| `mvn test` | Runs automated tests |
| `mvn package` | Creates JAR/WAR package |
| `mvn verify` | Runs verification lifecycle, including tests |
| `mvn clean` | Deletes generated `target/` output |
| `mvn clean package` | Cleans and packages the application |
| `mvn clean install` | Builds and installs artifact in local Maven repository |
| `mvn dependency:tree` | Displays dependency hierarchy |
| `mvn help:effective-pom` | Displays inherited and resolved POM |
| `mvn spring-boot:run` | Starts the Spring Boot app |
| `mvn -DskipTests package` | Packages without executing tests |
| `mvn -Dtest=ExpenseServiceTest test` | Runs one test class |

### Understand the Maven lifecycle

```text
validate -> compile -> test -> package -> verify -> install -> deploy
```

Maven executes earlier lifecycle phases automatically when you request a later phase. For example, `mvn package` also runs validation, compilation and tests.

## 9. Docker commands

Build the image:

```bash
docker build -t expense-tracker:1.0 .
```

Run the image when you already have a reachable MySQL database:

```bash
docker run -d --name expense-api \
  -p 8080:8080 \
  -e DB_URL='jdbc:mysql://YOUR_DB_HOST:3306/expense_db' \
  -e DB_USERNAME='expense_user' \
  -e DB_PASSWORD='YOUR_DB_PASSWORD' \
  expense-tracker:1.0
```

View logs and stop:

```bash
docker logs -f expense-api
docker stop expense-api
docker rm expense-api
```

## 10. Troubleshooting

**`mvn: command not found`**

Install Maven and configure `PATH`, then open a new terminal.

**`JAVA_HOME is not defined correctly`**

Set `JAVA_HOME` to the JDK 21 installation directory, not the `bin` directory.

**`Communications link failure`**

Check that MySQL is running, the hostname and port are correct, and the database user has permission.

**`Access denied for user`**

Check `DB_USERNAME` and `DB_PASSWORD`, and verify MySQL grants.

**Port 8080 already in use**

Run with another port:

```bash
SERVER_PORT=8081 mvn spring-boot:run
```

PowerShell:

```powershell
$env:SERVER_PORT="8081"
mvn spring-boot:run
```

**Tests fail because of database configuration**

Tests activate the `test` profile and use an in-memory H2 database. Run `mvn clean test` and inspect the first failure in the output.

## 11. GitHub – push this project

Create an empty GitHub repository, then run:

```bash
git init
git add .
git commit -m "Initial commit: Maven Expense Tracker API"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/expense-tracker-maven.git
git push -u origin main
```

GitHub Actions automatically runs the Maven build and tests on pushes and pull requests to `main` or `master`.

## 12. Production-readiness notes

This is an intermediate learning project, not a production-ready financial system. Before production use:

- Add authentication and authorization (for example, Spring Security and JWT).
- Associate each expense with an authenticated user and enforce ownership checks.
- Use Flyway or Liquibase database migrations instead of `ddl-auto: update`.
- Store secrets in a secret manager, never in Git.
- Add rate limiting, audit logging, monitoring and backups.
- Add stronger integration tests and database migration tests.
- Configure TLS and restrict database network access.

## 13. Suggested learning exercises

1. Add a `paymentMethod` field (CASH, CARD, UPI).
2. Add monthly expense reports.
3. Add a user entity and connect expenses to users.
4. Add authentication and role-based authorization.
5. Add Flyway migrations.
6. Add Docker image publishing to Docker Hub from GitHub Actions.
7. Deploy the container to an EC2 instance.
8. Deploy the application and MySQL to Kubernetes.

---

**Learning objective:** Understand how a real Java application uses Maven to resolve dependencies, compile code, execute tests, package an executable JAR, build a Docker image and run in an environment.


## 14. Deploy on AWS EC2 Ubuntu Linux

This section deploys the complete application on an Ubuntu EC2 instance. Docker Compose runs the Spring Boot API and MySQL together. MySQL is not published to the internet, and the API is bound to EC2 loopback (`127.0.0.1`) so remote access is through an SSH tunnel.

### EC2 prerequisites

- Ubuntu Server 22.04 LTS or 24.04 LTS.
- Suggested learning instance: `t3.small` or larger, with sufficient disk space.
- A key pair that allows SSH access.
- An EC2 security group allowing **TCP 22 from your own public IP only**.
- Do not add inbound rules for 3306 or 8080 for this SSH-tunnel setup.

> AWS may charge for EC2, EBS storage and data transfer. Stop or terminate resources when finished.

### Step 1 – Launch and connect to EC2

In the AWS Console, launch an Ubuntu EC2 instance, select/create a key pair, and attach a security group with SSH (TCP 22) restricted to your IP address.

From Windows Git Bash, connect:

```bash
chmod 400 your-key.pem
ssh -i your-key.pem ubuntu@EC2_PUBLIC_IP
```

Replace `your-key.pem` and `EC2_PUBLIC_IP` with your actual key filename and instance public IPv4 address.

### Step 2 – Update Ubuntu

Run on EC2:

```bash
sudo apt update
sudo apt upgrade -y
sudo apt install -y git unzip curl
```

### Step 3 – Install Docker Engine and Compose

If you copied this project folder to EC2, run:

```bash
chmod +x scripts/install-docker-ubuntu.sh
./scripts/install-docker-ubuntu.sh
```

Alternatively, install Docker before copying the project by following Docker's official Ubuntu Engine installation guide: https://docs.docker.com/engine/install/ubuntu/

Use `sudo docker` commands in this guide. This avoids changing Docker socket permissions or adding the EC2 user to the privileged `docker` group.

Verify:

```bash
sudo docker --version
sudo docker compose version
sudo systemctl is-active docker
```

### Step 4 – Copy the project from Windows to EC2

Run this from a **second Git Bash window on your Windows laptop**, not from inside the SSH session. First extract the project ZIP on your laptop, then:

```bash
scp -i your-key.pem -r expense-tracker-maven ubuntu@EC2_PUBLIC_IP:/home/ubuntu/
```

Connect to EC2 and enter the project:

```bash
cd /home/ubuntu/expense-tracker-maven
```

If you already pushed the project to GitHub, you can instead clone it on EC2:

```bash
git clone https://github.com/YOUR_USERNAME/expense-tracker-maven.git
cd expense-tracker-maven
```

### Step 5 – Configure passwords on EC2

```bash
cp .env.example .env
nano .env
```

Set strong, unique values:

```dotenv
DB_PASSWORD=replace_with_a_strong_app_password
MYSQL_ROOT_PASSWORD=replace_with_a_different_strong_root_password
```

Save in nano with `Ctrl+O`, Enter, then `Ctrl+X`.

Protect the file:

```bash
chmod 600 .env
```

Do not commit `.env` to GitHub. The `.gitignore` already excludes it.

### Step 6 – Build and deploy

```bash
chmod +x scripts/deploy-ec2.sh
./scripts/deploy-ec2.sh
```

This builds the JAR inside the Docker multi-stage build, builds the runtime image, creates the MySQL container and starts both services.

Check:

```bash
sudo docker compose ps
sudo docker compose logs -f app
```

Press `Ctrl+C` to stop following logs; this does not stop the containers.

### Step 7 – Confirm the API on EC2

Run on EC2:

```bash
curl -i http://127.0.0.1:8080/v3/api-docs
```

A successful response should return HTTP 200 and OpenAPI JSON. The Swagger UI is available at `/swagger-ui.html`.

### Step 8 – Access Swagger from your Windows laptop using SSH tunneling

Keep your EC2 SSH session available. Open a **new Git Bash terminal on Windows** and run:

```bash
ssh -i your-key.pem -L 8080:127.0.0.1:8080 ubuntu@EC2_PUBLIC_IP
```

Keep this tunnel terminal open. On your Windows browser, visit:

```text
http://localhost:8080/swagger-ui.html
```

You are viewing the application running on EC2 through the encrypted SSH tunnel. You do not need to open inbound port 8080 in the EC2 security group.

If local port 8080 is already in use on Windows, use a different laptop-side port, for example:

```bash
ssh -i your-key.pem -L 8081:127.0.0.1:8080 ubuntu@EC2_PUBLIC_IP
```

Then browse to `http://localhost:8081/swagger-ui.html`.

### Step 9 – Test an API from Swagger or Postman

Use `POST /api/v1/expenses` with:

```json
{
  "title": "EC2 deployment test",
  "description": "First expense created on AWS",
  "amount": 500.00,
  "category": "TRAVEL",
  "expenseDate": "2026-12-01"
}
```

Then try:

```text
GET    /api/v1/expenses
GET    /api/v1/expenses/1
GET    /api/v1/expenses/summary
DELETE /api/v1/expenses/1
```

Use the ID returned by your own POST request; it may not be `1`.

### Step 10 – Useful EC2 operations

```bash
# Container status
sudo docker compose ps

# Follow API logs
sudo docker compose logs -f app

# Follow MySQL logs
sudo docker compose logs -f mysql

# Restart the application stack
sudo docker compose restart

# Rebuild and deploy after changing source code
sudo docker compose up --build -d

# Stop containers but preserve MySQL data
sudo docker compose down

# Start again
sudo docker compose up -d

# WARNING: remove containers AND the persistent MySQL volume/data
sudo docker compose down -v
```

### Optional – Install Java 21 and Maven directly on EC2

The Docker build uses a Maven + JDK 21 build image, so Java and Maven do not need to be installed on the EC2 host for the Docker deployment. To practise Maven directly on Ubuntu as well:

```bash
sudo apt update
sudo apt install -y openjdk-21-jdk maven
java -version
mvn -version
```

From the project directory, run the tests and package the application:

```bash
mvn clean verify
ls -lh target/expense-tracker-1.0.0.jar
```

To run the JAR directly on EC2, you must also provide a reachable MySQL database and set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. The Compose deployment is the recommended route because it provisions the application and database together.

### EC2 troubleshooting

**SSH connection times out**
- Check the EC2 instance is running and has a public IPv4 address.
- Check security group inbound TCP 22 allows your current public IP.
- Check the correct key pair and username (`ubuntu` for Ubuntu images).

**Docker permission denied**
- Use `sudo docker ...` and `sudo docker compose ...` as shown.

**Application container keeps restarting**
```bash
sudo docker compose logs --tail=200 app
sudo docker compose logs --tail=200 mysql
```
Check database health, credentials in `.env`, and application startup errors.

**Cannot open Swagger from laptop**
- Confirm the SSH tunnel command is running and its terminal remains open.
- Confirm EC2 responds to `curl http://127.0.0.1:8080/v3/api-docs`.
- Browse to the correct laptop-side port (`8080` or `8081`).
- Do not expose port 8080 publicly just to solve a tunnel issue.

**EC2 disk or memory pressure**
```bash
df -h
free -h
sudo docker system df
```
Use an instance size with enough memory for both Java and MySQL. Avoid deleting Docker volumes unless you intend to delete database data.

