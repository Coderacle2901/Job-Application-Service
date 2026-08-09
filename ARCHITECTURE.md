┌─────────────────────────────────────────────────────────┐
│                     CLIENT (Postman)                     │
│                                                          │
│  POST /api/v1/applications/apply                        │
│  {                                                       │
│    "userId": "uuid",                                     │
│    "jobId":  "uuid"                                      │
│  }                                                       │
└─────────────────────────┬───────────────────────────────┘
│
▼
┌─────────────────────────────────────────────────────────┐
│                   SPRING BOOT SERVICE                    │
│                                                          │
│  ┌─────────────────────────────────────────────────┐    │
│  │              ApplicationController               │    │
│  │  - Receives the request                         │    │
│  │  - Validates the input                          │    │
│  │  - Passes to service layer                      │    │
│  └──────────────────────┬──────────────────────────┘    │
│                         │                                │
│                         ▼                                │
│  ┌─────────────────────────────────────────────────┐    │
│  │              ApplicationService                  │    │
│  │  - Fetches user from DB                         │    │
│  │  - Fetches resume from DB                       │    │
│  │  - Fetches job from DB                          │    │
│  │  - Saves application as PENDING                 │    │
│  │  - Calls AutomationService                      │    │
│  │  - Updates application to SUBMITTED or FAILED   │    │
│  │  - Returns response                             │    │
│  └──────────────────────┬──────────────────────────┘    │
│                         │                                │
│                         ▼                                │
│  ┌─────────────────────────────────────────────────┐    │
│  │              AutomationService                   │    │
│  │  - Builds the command to run Python             │    │
│  │  - Passes resume data and job URL               │    │
│  │  - Reads result from Python                     │    │
│  │  - Returns result to ApplicationService         │    │
│  └──────────────────────┬──────────────────────────┘    │
│                         │                                │
└─────────────────────────┼───────────────────────────────┘
│ Calls Python script
▼
┌─────────────────────────────────────────────────────────┐
│                   PYTHON SCRIPT                          │
│                                                          │
│  - Opens real browser using Playwright                  │
│  - Navigates to job URL                                 │
│  - Fills in all form fields                             │
│  - Uploads CV file                                      │
│  - Submits the application                              │
│  - Returns confirmation number                          │
└─────────────────────────┬───────────────────────────────┘
│ Submits to
▼
┌─────────────────────────────────────────────────────────┐
│                   JOB BOARD                              │
│            (Greenhouse - POC target)                     │
└────── ───────────────────────────────────────────────────┘

##package structure
com.cyberpurview/
│
├── controller/
│   └── ApplicationController.java
│       → receives HTTP requests
│       → validates input
│       → calls service layer
│
├── service/
│   ├── ApplicationService.java
│   │   → business logic
│   │   → coordinates everything
│   │
│   └── AutomationService.java
│       → calls Python script
│       → reads result
│
├── repository/
│   ├── UserRepository.java
│   ├── ResumeRepository.java
│   ├── JobRepository.java
│   └── JobApplicationRepository.java
│       → all database operations
│       → Spring Data JPA handles the queries
│
├── model/
│   ├── User.java
│   ├── Resume.java
│   ├── Job.java
│   └── JobApplication.java
│       → represent your database tables as Java objects
│       → Hibernate maps these to MySQL tables
│
├── dto/
│   ├── ApplyRequest.java
│   │   → what Postman sends to your API
│   │
│   └── ApplyResponse.java
│       → what your API sends back to Postman
│
├── enums/
│   └── ApplicationStatus.java
│       → PENDING, SUBMITTED, FAILED
│       → cleaner than using raw strings
│
├── exception/
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
│       → handles all errors cleanly
│       → returns proper error responses
│
└── config/
└── AutomationConfig.java
→ reads automation.python.script-path
from application.yml

##Data Pipeline
1. Postman sends POST /api/v1/applications/apply
   with userId and jobId

2. ApplicationController receives it
   validates userId and jobId are not empty
   passes to ApplicationService

3. ApplicationService:
   a. Queries users table       → gets John Doe
   b. Queries resumes table     → gets his resume + cv_file_path
   c. Queries jobs table        → gets the Greenhouse job URL
   d. Checks duplicates         → has John already applied?
   e. Saves to job_applications → status: PENDING
   f. Calls AutomationService

4. AutomationService:
   a. Builds Python command with all needed data
   b. Runs Python script as a process
   c. Reads what Python prints back
   d. Parses the JSON result
   e. Returns result to ApplicationService

5. Python script:
   a. Opens Chromium browser
   b. Goes to Greenhouse job URL
   c. Fills first name, last name, email, phone
   d. Uploads cv_file_path PDF
   e. Submits form
   f. Prints JSON result back to Spring Boot

6. ApplicationService receives result:
    - If success → updates job_applications to SUBMITTED
    - If failure → updates job_applications to FAILED

7. ApplicationController returns response to Postman:
   {
   "applicationId": "uuid",
   "status": "SUBMITTED",
   "confirmation": "GH-123456",
   "message": "Application submitted successfully"
   }

    



