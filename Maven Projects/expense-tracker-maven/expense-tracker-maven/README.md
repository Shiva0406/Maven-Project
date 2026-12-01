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
