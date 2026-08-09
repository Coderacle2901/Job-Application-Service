# Job Application Service

A Spring Boot REST API that automates job application submissions to ATS platforms. The service orchestrates the full application flow — fetching user and resume data from a MySQL database, delegating browser automation to a Python FastAPI service, and persisting application results.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [Tech Stack](#tech-stack)
4. [Prerequisites](#prerequisites)
5. [Project Structure](#project-structure)
6. [Database Setup](#database-setup)
7. [Configuration](#configuration)
8. [Running the Service](#running-the-service)
9. [API Endpoints](#api-endpoints)
10. [Testing with Postman](#testing-with-postman)
11. [Testing with cURL](#testing-with-curl)
12. [Error Handling](#error-handling)
13. [Logging](#logging)
14. [Related Services](#related-services)

---

## Project Overview

The Job Application Service is the Java/Spring Boot layer of a polyglot microservices system. It is responsible for:

- Receiving application requests via a REST API
- Fetching user, resume, and job data from MySQL
- Checking for duplicate applications
- Saving application records as PENDING before automation begins
- Calling the Python automation service to perform the actual browser-based form submission
- Updating the application record to SUBMITTED or FAILED based on the automation result
- Returning a structured response to the caller

The service does **not** perform any browser automation itself. That concern is fully delegated to the Python FastAPI + Playwright service.

---

## Architecture

```
Postman / Client
      |
      v
ApplicationController  (Spring Boot - Port 8080)
      |
      v
ApplicationService  (@Transactional)
      |
      |--- UserService      --> users table
      |--- ResumeService    --> resumes table
      |--- JobService       --> jobs table
      |--- AutomationService --> HTTP POST --> Python FastAPI (Port 8081)
      |
      v
JobApplicationRepository  --> job_applications table
```

The Spring Boot service calls the Python service via `RestTemplate`. The Python service handles all Playwright browser automation and returns a result (SUBMITTED or FAILED) with an optional confirmation or error message.

---

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Runtime |
| Spring Boot | 3.5.11 | Application framework |
| Spring Data JPA | 3.5.9 | Database ORM |
| Hibernate | 6.6.42 | JPA implementation |
| MySQL Connector/J | 9.6.0 | Database driver |
| HikariCP | 6.3.3 | Connection pooling |
| Lombok | 1.18.42 | Boilerplate reduction |
| Jackson | 2.19.4 | JSON serialization |
| Spring Validation | 3.5.11 | Request validation |
| Spring DevTools | 3.5.11 | Hot reload during development |

---

## Prerequisites

Before running the service, ensure the following are installed and running:

- **Java 17** — [Download](https://adoptium.net/)
- **Maven** — bundled with IntelliJ or installed separately
- **MySQL 8.x** — running locally on port 3306
- **Python FastAPI Automation Service** — must be running on port 8081 before submitting applications (see [Related Services](#related-services))

---

## Project Structure

```
src/main/java/com/cyberpurview/job_application_service/
│
├── JobApplicationServiceApplication.java       # Main entry point
│
├── enums/
│   └── ApplicationStatus.java                  # PENDING, SUBMITTED, FAILED
│
├── user/
│   ├── User.java                               # @Immutable entity
│   ├── UserRepository.java                     # findByEmail, existsByEmail
│   └── services/UserServiceImpl.java           # Read-only user operations
│
├── resume/
│   ├── Resume.java                             # @Immutable entity
│   ├── ResumeRepository.java                   # findActiveResumeWithCvByUserId
│   └── services/ResumeServiceImpl.java         # Read-only resume operations
│
├── job/
│   ├── Job.java                                # @Immutable entity
│   ├── JobRepository.java                      # findByPlatform, findByJobUrl
│   └── services/JobServiceImpl.java            # Read-only job operations
│
├── application/
│   ├── JobApplication.java                     # Hibernate-managed entity
│   ├── JobApplicationRepository.java           # Duplicate check, recent apps
│   ├── AutomationResult.java                   # submitted() / failed() factory
│   ├── services/
│   │   ├── application/ApplicationServiceImpl.java  # Full orchestration flow
│   │   └── application/AutomationService.java       # Calls Python via RestTemplate
│   └── controllers/ApplicationController.java  # Only controller in the project
│
├── dto/
│   ├── ApplyRequestDto.java                    # userId, jobId
│   └── ApplyResponseDto.java                   # Full application response
│
├── exception/
│   ├── custom/ResourceNotFoundException.java   # 404
│   ├── custom/DuplicateApplicationException.java # 409
│   └── handlers/GlobalExceptionHandler.java    # Centralized error responses
│
└── config/
    ├── AutomationConfig.java                   # Python service URL, timeout, headless
    └── JacksonConfig.java                      # ObjectMapper + RestTemplate beans
```

---

## Database Setup

The database is **not** created automatically. You must create it and insert the initial mock data manually before starting the service.

### Step 1 — Create the database

```sql
CREATE DATABASE job_automation_poc;
USE job_automation_poc;
```

### Step 2 — Create tables (users, resumes, jobs)

These three tables are manually managed and treated as read-only by Hibernate (`@Immutable`). The `job_applications` table is created automatically by Hibernate on startup.

```sql
CREATE TABLE users (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(50),
    location VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE resumes (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    summary TEXT,
    skills JSON,
    experience JSON,
    education JSON,
    ats_score INT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    cv_file_path VARCHAR(500),
    CONSTRAINT fk_resume_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE jobs (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    title VARCHAR(255),
    company VARCHAR(255),
    location VARCHAR(255),
    job_url VARCHAR(1000),
    platform VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

> **Note:** The `job_applications` table is created automatically by Hibernate (`ddl-auto: update`) on first startup. Do not create it manually.

### Step 3 — Insert mock data

```sql
-- User
INSERT INTO users (id, full_name, email, phone, location, created_at)
VALUES (UUID(), 'John Doe', 'johndoe@gmail.com', '+1234567890', 'New York USA', NOW());

-- Resume
INSERT INTO resumes (id, user_id, summary, skills, experience, education, ats_score, is_active, created_at, cv_file_path)
VALUES (
    UUID(),
    (SELECT id FROM users WHERE email = 'johndoe@gmail.com'),
    'Backend Java developer with experience in Spring Boot and microservices.',
    '["Java", "Spring Boot", "MySQL", "Docker", "Microservices"]',
    '[{"company": "Tech Corp", "title": "Junior Developer", "duration": "2023 - Present"}]',
    '[{"institution": "State University", "degree": "B.Sc. Computer Science", "year": "2023"}]',
    87, 1, NOW(),
    'C:/resumes/john_doe_cv.pdf'
);

-- Job
INSERT INTO jobs (id, title, company, location, job_url, platform, created_at)
VALUES (
    UUID(),
    'Backend Engineer - Java',
    'Easyship',
    'Bangalore',
    'https://job-boards.greenhouse.io/easyship/jobs/4609487006',
    'greenhouse',
    NOW()
);
```

### Step 4 — Retrieve UUIDs for testing

After inserting, run these queries to get the UUIDs you will need for API requests:

```sql
SELECT id, full_name, email FROM users;
SELECT id, title, company, platform FROM jobs;
```

### Database Tables Overview

| Table | Managed By | Purpose |
|---|---|---|
| `users` | Manual / Read-only | Stores applicant personal details |
| `resumes` | Manual / Read-only | Stores resume data, skills, CV file path |
| `jobs` | Manual / Read-only | Stores job listings with ATS platform and URL |
| `job_applications` | Hibernate (auto-created) | Tracks every application attempt and its outcome |

#### job_applications columns

| Column | Type | Description |
|---|---|---|
| `id` | VARCHAR(36) | UUID generated on save via @PrePersist |
| `user_id` | VARCHAR(36) | FK reference to users |
| `resume_id` | VARCHAR(36) | FK reference to resumes |
| `job_id` | VARCHAR(36) | FK reference to jobs |
| `platform` | VARCHAR | ATS platform name (e.g. greenhouse) |
| `status` | ENUM | PENDING then SUBMITTED or FAILED |
| `confirmation_number` | VARCHAR | Set on successful submission |
| `error_message` | TEXT | Set on failed submission |
| `applied_at` | TIMESTAMP | Set when final status is recorded |
| `created_at` | TIMESTAMP | Set when record is first created as PENDING |

---

## Configuration

All configuration lives in `src/main/resources/application.yml`.

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/job_automation_poc
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      connection-timeout: 20000
      maximum-pool-size: 10
      minimum-idle: 5
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    open-in-view: false

server:
  port: 8080

automation:
  python:
    service-url: http://127.0.0.1:8081
    timeout-seconds: 120
    headless: false

logging:
  level:
    com.cyberpurview: DEBUG
    org.hibernate.SQL: DEBUG
  file:
    name: logs/job-application-service.log
```

**Key settings explained:**

| Setting | Description |
|---|---|
| `ddl-auto: update` | Hibernate creates or updates `job_applications` on startup. Never use `create` or `create-drop` in production. |
| `open-in-view: false` | Prevents lazy loading during view rendering. Always keep this disabled. |
| `automation.python.service-url` | Must match the port the Python automation service is running on. |
| `automation.python.headless` | Set to `false` to watch the browser during demos. Set to `true` in production. |
| `automation.python.timeout-seconds` | How long Spring Boot waits for Python to respond before treating the call as failed. |

---

## Environment Setup

If this is your first time running the service, follow these steps to install all required tools before proceeding to [Running the Service](#running-the-service).

### Step 1 — Install Java 17

1. Go to [https://adoptium.net/](https://adoptium.net/)
2. Download the **Temurin 17 LTS** installer for your operating system
3. Run the installer and follow the prompts
4. Verify the installation:

```bash
java -version
```

Expected output:
```
openjdk version "17.x.x" ...
```

> **Windows users:** During installation, check the option to **Set JAVA_HOME variable** and **Add to PATH**. If you missed this, set it manually:
> 1. Search for "Environment Variables" in Windows search
> 2. Under System Variables, click New: `JAVA_HOME` = `C:\Program Files\Eclipse Adoptium\jdk-17.x.x.x-hotspot`
> 3. Edit the `Path` variable and add: `%JAVA_HOME%\bin`

---

### Step 2 — Install Maven

Maven is the build tool used to compile and run the Spring Boot service.

**Windows:**
1. Download the binary zip from [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi)
2. Extract it to a folder, e.g. `C:\apache-maven-3.9.x`
3. Add Maven to your PATH:
    - Search "Environment Variables" in Windows search
    - Edit the `Path` variable and add: `C:\apache-maven-3.9.x\bin`
4. Verify:

```bash
mvn -version
```

Expected output:
```
Apache Maven 3.9.x
Java version: 17.x.x
```

**macOS (using Homebrew):**
```bash
brew install maven
mvn -version
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install maven
mvn -version
```

> **IntelliJ IDEA users:** Maven is bundled with IntelliJ. You do not need to install it separately. Use the built-in Maven panel or click the Run button directly on `JobApplicationServiceApplication.java`.

---

### Step 3 — Install MySQL 8

1. Download MySQL Community Server from [https://dev.mysql.com/downloads/mysql/](https://dev.mysql.com/downloads/mysql/)
2. Run the installer
3. During setup, set a root password and remember it — you will need it in `application.yml`
4. Verify MySQL is running:

```bash
mysql -u root -p
```

If the MySQL shell opens, the installation was successful. Type `exit` to leave.

> **Optional:** Install **MySQL Workbench** from [https://dev.mysql.com/downloads/workbench/](https://dev.mysql.com/downloads/workbench/) for a visual interface to run SQL queries.

---

### Step 4 — Install IntelliJ IDEA (Recommended IDE)

1. Download the **Community Edition** (free) from [https://www.jetbrains.com/idea/download/](https://www.jetbrains.com/idea/download/)
2. Run the installer
3. On first launch, open the project by selecting **File > Open** and navigating to the `job-application-service` folder

IntelliJ will automatically detect the `pom.xml` and import the Maven project. Wait for it to finish downloading dependencies before running.

---

### Step 5 — Install Python 3.11 (for the Automation Service)

The Python service must be running before you can submit applications. See the **Automation Service README** for full Python setup instructions.

Quick summary:
1. Download Python 3.11 from [https://www.python.org/downloads/release/python-3119/](https://www.python.org/downloads/release/python-3119/)
2. During installation on Windows, check **Add Python to PATH**
3. Verify:

```bash
python --version
# Should show Python 3.11.x
```

---

### Step 6 — Clone or copy the project

If receiving the project as a ZIP file (Google Drive):
1. Download and extract the ZIP
2. Open IntelliJ IDEA
3. Select **File > Open** and open the extracted `job-application-service` folder
4. Wait for Maven to finish importing dependencies (progress bar at the bottom of IntelliJ)

---

### Step 7 — Configure application.yml

Open `src/main/resources/application.yml` and update the database credentials:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/job_automation_poc
    username: root
    password: YOUR_MYSQL_PASSWORD_HERE
```

Replace `YOUR_MYSQL_PASSWORD_HERE` with the root password you set during MySQL installation.

---

Once all steps above are complete, proceed to [Database Setup](#database-setup) to create the tables and insert mock data, then [Running the Service](#running-the-service).

---

## Running the Service

### Step 1 — Ensure MySQL is running

Verify your MySQL instance is up and the `job_automation_poc` database exists with tables and mock data from the [Database Setup](#database-setup) section.

### Step 2 — Ensure the Python automation service is running

The Spring Boot service will start without the Python service, but any application submission will fail. Start the Python service first:

```bash
cd C:/automation/scripts
venv\Scripts\activate
uvicorn main:app --reload --port 8081
```

Verify it is healthy:

```bash
curl http://127.0.0.1:8081/health
```

### Step 3 — Run the Spring Boot service

**From IntelliJ IDEA:**
Open the project and click the green Run button on `JobApplicationServiceApplication.java`.

**From the command line:**
```bash
cd path/to/job-application-service
mvn spring-boot:run
```

**Or using the packaged JAR:**
```bash
mvn clean package -DskipTests
java -jar target/job-application-service-0.0.1-SNAPSHOT.jar
```

### Step 4 — Verify startup

On successful startup you will see:
```
Started JobApplicationServiceApplication in X seconds
Tomcat started on port 8080 (http)
```

Test the health endpoint:
```bash
curl http://localhost:8080/api/v1/applications/health
```

---

## API Endpoints

Base URL: `http://localhost:8080/api/v1`

### POST /applications/apply

Submits a job application for a user. Triggers the full orchestration flow including database lookups, duplicate checking, automation, and result persistence.

**Request Body:**
```json
{
  "userId": "53bea2a2-1d22-11f1-9663-a0481cc676d3",
  "jobId": "25d182da-1d23-11f1-9663-a0481cc676d3"
}
```

**Success Response — 200 OK:**
```json
{
  "applicationId": "40f93469-bb92-43cd-b190-575923750c76",
  "status": "SUBMITTED",
  "message": "Application submitted successfully",
  "confirmationNumber": "Application submitted for John Doe",
  "company": "Easyship",
  "jobTitle": "Backend Engineer - Java",
  "appliedAt": "2026-03-14T12:00:00"
}
```

**Partial Success Response — 206 Partial Content:**

Returned when the application record was saved but automation failed.
```json
{
  "applicationId": "40f93469-bb92-43cd-b190-575923750c76",
  "status": "FAILED",
  "message": "Application failed: Form validation failed: ...",
  "confirmationNumber": null,
  "company": "Easyship",
  "jobTitle": "Backend Engineer - Java",
  "appliedAt": null
}
```

---

### GET /applications/user/{userId}

Returns all applications submitted by a user.

**Example:** `GET /api/v1/applications/user/53bea2a2-1d22-11f1-9663-a0481cc676d3`

**Response — 200 OK:**
```json
[
  {
    "applicationId": "40f93469-bb92-43cd-b190-575923750c76",
    "status": "SUBMITTED",
    "company": "Easyship",
    "jobTitle": "Backend Engineer - Java",
    "appliedAt": "2026-03-14T12:00:00"
  }
]
```

---

### GET /applications/{applicationId}

Returns a single application by its ID.

**Example:** `GET /api/v1/applications/40f93469-bb92-43cd-b190-575923750c76`

**Response — 200 OK:**
```json
{
  "applicationId": "40f93469-bb92-43cd-b190-575923750c76",
  "status": "SUBMITTED",
  "message": "Application submitted successfully",
  "confirmationNumber": "Application submitted for John Doe",
  "company": "Easyship",
  "jobTitle": "Backend Engineer - Java",
  "appliedAt": "2026-03-14T12:00:00"
}
```

---

### GET /applications/health

Health check endpoint.

**Response — 200 OK:**
```json
{
  "status": "Job Application Service is running",
  "port": 8080
}
```

---

## Testing with Postman

### Setup

1. Open Postman
2. Set the base URL to `http://localhost:8080`
3. Add the header `Content-Type: application/json` on all POST requests

### Submit an Application

```
Method:  POST
URL:     http://localhost:8080/api/v1/applications/apply
Headers: Content-Type: application/json

Body (raw JSON):
{
  "userId": "<your-user-uuid>",
  "jobId": "<your-job-uuid>"
}
```

To get the correct UUIDs run this in MySQL Workbench:
```sql
SELECT id, full_name FROM users;
SELECT id, title, company FROM jobs;
```

### Get Applications by User

```
Method: GET
URL:    http://localhost:8080/api/v1/applications/user/<userId>
```

### Get Application by ID

```
Method: GET
URL:    http://localhost:8080/api/v1/applications/<applicationId>
```

### Health Check

```
Method: GET
URL:    http://localhost:8080/api/v1/applications/health
```

---

## Testing with cURL

### Health Check

```bash
curl -X GET http://localhost:8080/api/v1/applications/health
```

### Submit an Application

```bash
curl -X POST http://localhost:8080/api/v1/applications/apply \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "53bea2a2-1d22-11f1-9663-a0481cc676d3",
    "jobId": "25d182da-1d23-11f1-9663-a0481cc676d3"
  }'
```

### Get All Applications for a User

```bash
curl -X GET http://localhost:8080/api/v1/applications/user/53bea2a2-1d22-11f1-9663-a0481cc676d3
```

### Get a Single Application by ID

```bash
curl -X GET http://localhost:8080/api/v1/applications/40f93469-bb92-43cd-b190-575923750c76
```

---

## Error Handling

All errors are returned in a consistent JSON format:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: abc-123",
  "timestamp": "2026-03-14T12:00:00"
}
```

| HTTP Status | Scenario |
|---|---|
| 400 Bad Request | Missing or invalid request fields (e.g. blank userId) |
| 404 Not Found | User, resume, or job not found in the database |
| 409 Conflict | Duplicate application — user has already applied to this job |
| 206 Partial Content | Application saved but automation failed |
| 500 Internal Server Error | Unexpected server error |

---

## Logging

Logs are written to both the console and a rolling file.

**Log file location:** `logs/job-application-service.log`

**Log levels configured:**
- `com.cyberpurview` — DEBUG (all service and controller activity)
- `org.hibernate.SQL` — DEBUG (all SQL queries printed to console)

Each step of the application flow is logged, making it easy to trace a request end to end:

```
INFO  ApplicationController   - Received apply request - userId: ... | jobId: ...
INFO  ApplicationServiceImpl  - Processing application request
DEBUG ApplicationServiceImpl  - Step 1: Fetching user
DEBUG ApplicationServiceImpl  - User found: John Doe (johndoe@gmail.com)
DEBUG ApplicationServiceImpl  - Step 2: Fetching active resume
DEBUG ApplicationServiceImpl  - Resume found - ATS score: 87 | CV: C:/resumes/john_doe_cv.pdf
DEBUG ApplicationServiceImpl  - Step 3: Fetching job
DEBUG ApplicationServiceImpl  - Job found: Backend Engineer - Java at Easyship
DEBUG ApplicationServiceImpl  - Step 4: Checking for duplicate application
DEBUG ApplicationServiceImpl  - Step 5: Saving application as PENDING
INFO  ApplicationServiceImpl  - Application saved with id: ... | status: PENDING
INFO  ApplicationServiceImpl  - Step 6: Triggering automation
INFO  AutomationService       - Calling Python automation service
INFO  ApplicationServiceImpl  - Automation result - status: SUBMITTED
INFO  ApplicationServiceImpl  - Application updated - final status: SUBMITTED
```

---

## Related Services

This service is part of a polyglot microservices system. The browser automation layer is a separate Python FastAPI service.

| Service | Language | Port | Location |
|---|---|---|---|
| Job Application Service | Java / Spring Boot | 8080 | This repository |
| Automation Service | Python / FastAPI + Playwright | 8081 | `C:/automation/scripts/` |

See the **Automation Service README** located at `C:/automation/scripts/README.md` for full setup and running instructions for the Python service.