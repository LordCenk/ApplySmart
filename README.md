# ApplySmart 🎯
### AI-Powered Job Search Automation & ATS Optimization Platform(Built in Java)

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg?logo=springboot)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange.svg?logo=openjdk)](https://www.oracle.com/java/)
[![React](https://img.shields.io/badge/React-18.3-blue.svg?logo=react)](https://react.dev/)
[![Vite](https://img.shields.io/badge/Vite-5.2-purple.svg?logo=vite)](https://vitejs.dev/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg?logo=postgresql)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Build Status](https://img.shields.io/badge/Build-Passing-success.svg)]()

ApplySmart is an enterprise-grade, full-stack application designed to automate, streamline, and optimize the modern technical job search lifecycle. It bridges the gap between candidate resumes and applicant tracking systems (ATS) using intelligent document parsing, algorithmic skill taxonomy extraction, composite ATS scoring, automated Quartz follow-up reminders, and pipeline Kanban tracking.

---

## 📑 Table of Contents

- [Core Capabilities & Features](#-core-capabilities--features)
- [System Architecture](#-system-architecture)
- [Technology Stack](#-technology-stack)
- [Repository Structure](#-repository-structure)
- [Database Schema & Data Model](#-database-schema--data-model)
- [Local Setup & Getting Started (Clone to Run)](#-local-setup--getting-started-clone-to-run)
  - [Prerequisites](#prerequisites)
  - [Option A: Rapid Local Development (Zero-Config H2 Database)](#option-a-rapid-local-development-zero-config-h2-database)
  - [Option B: Containerized Full-Stack with Docker Compose (PostgreSQL)](#option-b-containerized-full-stack-with-docker-compose-postgresql)
  - [Option C: Production Standalone Build & Run](#option-c-production-standalone-build--run)
- [Default Access URLs & Credentials](#-default-access-urls--credentials)
- [REST API Reference & Endpoints](#-rest-api-reference--endpoints)
- [Postman API Collection](#-postman-api-collection)
- [Configuration & Environment Profiles](#-configuration--environment-profiles)
- [Automated Testing & Build Verification](#-automated-testing--build-verification)
- [Troubleshooting & FAQs](#-troubleshooting--faqs)
- [License](#-license)

---

## 🚀 Core Capabilities & Features

### 1. Multi-Format Document Parsing Engine
- Ingests resumes in **PDF**, **DOCX**, **TXT**, and scanned image formats.
- Employs **Apache Tika 2.9**, **Apache PDFBox 3.0**, **Apache POI 5.2**, and **Tess4J (Tesseract OCR)** for robust optical character recognition and metadata extraction.
- Parses contact details (email, phone, LinkedIn, GitHub), years of experience, core competencies, and work history sections.

### 2. Composite ATS Scoring Algorithm (3-Tier Engine)
The platform evaluates candidate alignment against job descriptions using an algorithmic weighted evaluation:
- **55% Normalized Skill Overlap**: Matches candidate skills against required technical competencies using a normalized taxonomy.
- **30% Keyword & Content Similarity**: Calculates TF-IDF and Cosine Similarity over raw document text to verify semantic and contextual alignment.
- **15% Experience Calibration**: Evaluates candidate tenure against the minimum required years of professional experience.
- Generates actionable gap analysis, missing keyword warnings, and tailored resume optimization recommendations.

### 3. Target Job Description Management & Parser
- Saves and categorizes job postings across companies, titles, salary bands, and locations.
- Automatically extracts required vs. preferred technical skills, degree requirements, and core responsibilities.

### 4. Kanban Application Pipeline Tracker
- Organizes the job application lifecycle across structured stages:
  - `SAVED` ➔ `APPLIED` ➔ `INTERVIEWING` ➔ `OFFERED` ➔ `REJECTED`
- Tracks submission dates, company contacts, expected salary, and interview feedback notes.

### 5. Automated Follow-Up Reminders (Quartz Scheduler)
- Schedules proactive alerts for recruiter follow-ups, interview preparations, and thank-you notes.
- Integrated with **Quartz Scheduler 2.3** for automated status tracking and background alert dispatch.

### 6. Analytics & Conversion Dashboard
- Visualizes pipeline velocity, interview conversion rate, average ATS match scores, and skill bottlenecks.

### 7. Modern Embark-Inspired UI
- Crafted with **React 18** and **Vanilla CSS** (no Tailwind dependency).
- Features a clean layout with pastel accents (Sage, Lavender, Amber, Rose, Sky), responsive layout, and a built-in offline demo fallback state.

---

## 🏛 System Architecture

```mermaid
graph TD
    Client["Client Browser (React 18 + Vite SPA)<br/>Port: 3000"]
    Proxy["Vite Dev Proxy / Nginx<br/>Rewrites /api/v1 -> Backend"]
    
    subgraph Spring_Boot_Application ["ApplySmart Backend (Spring Boot 3.2.5 / Java 17) - Port: 8080"]
        Security["Spring Security 6.0<br/>Stateless JWT Filter"]
        
        subgraph Controllers ["REST Controller Layer (/api/v1)"]
            AuthController["AuthController (/auth)"]
            ResumeController["ResumeController (/resumes)"]
            JobController["JobController (/jobs)"]
            MatchController["MatchController (/matches)"]
            AppController["ApplicationController (/applications)"]
            ReminderController["ReminderController (/reminders)"]
            DashController["Dashboard & Analytics (/dashboard, /analytics)"]
        end

        subgraph Services ["Core Business Service Layer"]
            DocParser["DocumentParserService<br/>(Apache Tika + PDFBox + POI + OCR)"]
            AtsEngine["AtsScoringService & KeywordSimilarity<br/>(Cosine / TF-IDF / Skill Taxonomy)"]
            JobParser["JobDescriptionParser"]
            Scheduler["Quartz Scheduler Service<br/>(Follow-up Reminders & Jobs)"]
            AuthService["AuthService & UserDetails<br/>(BCrypt + JJWT 0.12)"]
        end
        
        Repositories["Spring Data JPA Repository Layer"]
    end

    subgraph Storage ["Persistence & File Storage"]
        H2["H2 In-Memory DB (Dev Profile)"]
        Postgres["PostgreSQL 16 DB (Prod Profile)"]
        Uploads["Physical Storage (/uploads)<br/>Resumes, JDs, Avatars"]
    end

    Client -->|HTTP Requests| Proxy
    Proxy -->|REST /api/v1| Security
    Security --> Controllers
    Controllers --> Services
    Services --> Repositories
    Repositories --> H2
    Repositories --> Postgres
    Services --> Uploads
```

---

## 🛠 Technology Stack

| Layer | Technology | Version | Purpose / Rationale |
| :--- | :--- | :--- | :--- |
| **Backend Runtime** | Java OpenJDK | 17 LTS | Modern LTS Java runtime with pattern matching & records |
| **Backend Framework** | Spring Boot | 3.2.5 | Production-grade framework, DI, auto-configuration |
| **Security & Auth** | Spring Security + JJWT | 6.x / 0.12.5 | Stateless authentication via signed JWT Bearer tokens |
| **ORM & Data** | Spring Data JPA / Hibernate | 6.x | Type-safe repository abstraction and relationship mappings |
| **Database (Dev)** | H2 In-Memory Database | 2.2.x | Zero-setup instant development & continuous integration |
| **Database (Prod)** | PostgreSQL | 16-alpine | ACID-compliant relational storage for enterprise deployment |
| **Document Parsing** | Apache Tika | 2.9.2 | MIME detection and metadata extraction across document formats |
| **PDF Processing** | Apache PDFBox | 3.0.2 | High-fidelity text extraction from structured PDF resumes |
| **Word Processing** | Apache POI | 5.2.5 | Native extraction from Microsoft Word `.docx` documents |
| **OCR Engine** | Tess4J (Tesseract) | 5.11.0 | Optical character recognition for scanned resumes and images |
| **Background Jobs** | Quartz Scheduler | 2.3.2 | In-memory/clustered job scheduling for reminders & alerts |
| **API Documentation** | SpringDoc OpenAPI / Swagger | 2.5.0 | Interactive API testing documentation at `/swagger-ui.html` |
| **Frontend Framework** | React | 18.3.1 | Declarative component architecture |
| **Build Tool & Bundler** | Vite | 5.2.11 | Sub-second HMR and optimized production bundling |
| **Iconography** | Lucide React | 0.378.0 | Clean, lightweight SVG icon system |
| **Styling** | Vanilla CSS (Custom Design System) | Native | Flexible, zero-dependency Embark-style design system |
| **Containerization** | Docker & Docker Compose | 3.8 Spec | Multi-stage reproducible container environment |

---

## 📁 Repository Structure

```text
ApplySmart/
├── .mvn/                           # Maven wrapper distribution files
│   └── wrapper/maven-wrapper.properties
├── backend/                        # Spring Boot backend source code
│   ├── pom.xml                     # Backend dependencies & build plugins
│   └── src/
│       ├── main/
│       │   ├── java/com/shashank/jobautomation/
│       │   │   ├── config/         # Security, Swagger, Mail, Quartz, AI configs
│       │   │   ├── constant/       # Enums (ApplicationStatus, MatchLevel, etc.)
│       │   │   ├── controller/     # REST Endpoints (Auth, Resumes, Jobs, Matches, etc.)
│       │   │   ├── dto/            # Request and Response transfer objects
│       │   │   ├── entity/         # JPA Entities (User, Resume, JobDescription, etc.)
│       │   │   ├── exception/      # Global error handlers & custom exceptions
│       │   │   ├── mapper/         # Entity-to-DTO conversion mappers
│       │   │   ├── repository/     # Spring Data JPA Repository interfaces
│       │   │   ├── security/       # JWT token provider & authentication filter
│       │   │   ├── service/        # Business logic (Parser, ATS, Matching, Quartz)
│       │   │   └── JobAutomationApplication.java # Spring Boot entry point
│       │   └── resources/
│       │       ├── application.properties       # Base application settings
│       │       ├── application-dev.properties   # H2 in-memory dev profile
│       │       ├── application-prod.properties  # PostgreSQL production profile
│       │       ├── application-test.properties  # Test runner profile
│       │       └── prompts/                     # AI prompt templates
│       └── test/                   # Integration and unit tests
├── database/                       # Database scripts
│   ├── schema.sql                  # PostgreSQL / ANSI DDL table definitions
│   ├── seed.sql                    # Seed data (Pre-populated Skills Taxonomy)
│   └── migrations/                 # Directory for future schema migration scripts
├── docs/                           # Project technical documentation
│   ├── architecture.md             # Architecture overview
│   ├── api-spec.md                 # API documentation
│   ├── database-design.md          # ER diagrams & schema notes
│   ├── setup.md                    # Environment installation guide
│   └── workflow.md                 # Application lifecycle walkthrough
├── frontend/                       # React / Vite SPA frontend
│   ├── package.json                # Frontend dependencies and npm scripts
│   ├── vite.config.js              # Vite server & backend API proxy configuration
│   ├── index.html                  # HTML5 entry page with Google Fonts
│   └── src/
│       ├── components/             # Reusable UI components (Navbar, AuthModal)
│       ├── pages/                  # Page views (Dashboard, ResumeUpload, AtsMatcher, etc.)
│       ├── services/api.js         # API client with automatic offline demo fallback
│       ├── index.css               # Design system tokens and styles
│       ├── App.jsx                 # Main state router
│       └── main.jsx                # React DOM root entry
├── logs/                           # Runtime application logs directory (.gitkeep)
├── postman/                        # Postman collection for API validation
│   └── JobAutomation.postman_collection.json
├── scripts/                        # Database backup and maintenance scripts
├── uploads/                        # Physical storage for user files (.gitkeep)
│   ├── resumes/                    # Uploaded resume documents (PDF, DOCX)
│   ├── job-descriptions/           # Saved job posting files
│   └── profile-images/             # User avatar images
├── .gitignore                      # Production git ignore configuration
├── docker-compose.yml              # Multi-container orchestration (DB, Backend, Frontend)
├── Dockerfile                      # Multi-stage container build for Spring Boot
├── mvnw & mvnw.cmd                 # Maven wrapper scripts (Linux & Windows)
├── pom.xml                         # Aggregator root Maven POM
└── README.md                       # Master project source of truth
```

---

## 🗄 Database Schema & Data Model

The schema uses foreign keys, cascading deletions, and performance indexes:

```text
       +------------------+             +----------------------+
       |      users       |             |        skills        |
       +------------------+             +----------------------+
       | id (PK)          |             | id (PK)              |
       | email (UNIQUE)   |             | name (UNIQUE)        |
       | password         |             | category             |
       | full_name        |             | description          |
       | role             |             +----------------------+
       +--------+---------+                     ^          ^
                | 1                             |          |
                |                               |          |
         +------+------+                        |          |
         |             |                        |          |
         v *           v *                      | *        | *
+----------------+  +--------------------+  +---+----+ +---+----+
|    resumes     |  |  job_descriptions  |  | resume | |  job   |
+----------------+  +--------------------+  | _skills| | _skills|
| id (PK)        |  | id (PK)            |  +--------+ +--------+
| user_id (FK)   |  | user_id (FK)       |
| file_path      |  | raw_content        |
| parsed_content |  | parsed_requirements|
| years_of_exp   |  | min/max_salary     |
+-------+--------+  +---------+----------+
        | 1                   | 1
        |                     |
        +----------+----------+
                   |
                   v *
         +-------------------+
         |   match_results   |
         +-------------------+
         | id (PK)           |
         | resume_id (FK)    |
         | job_id (FK)       |
         | match_score       |
         | matching_skills   |
         | missing_skills    |
         | ats_feedback      |
         +-------------------+
                   |
         +---------+---------+
         |                   |
         v *                 v *
+--------------------+  +--------------------+
|    applications    |  |     reminders      |
+--------------------+  +--------------------+
| id (PK)            |  | id (PK)            |
| user_id (FK)       |  | user_id (FK)       |
| job_id (FK)        |  | application_id (FK)|
| resume_id (FK)     |  | title              |
| status (KANBAN)    |  | reminder_time      |
| salary             |  | status             |
| applied_date       |  | quartz_job_id      |
+--------------------+  +--------------------+
```

---

## 💻 Local Setup & Getting Started (Clone to Run)

### Prerequisites

Verify the following tools are installed on your machine:
- **Java**: OpenJDK 17 or higher (`java -version`)
- **Node.js**: v18.0.0 or higher (`node -v`)
- **npm**: v9.0.0 or higher (`npm -v`)
- **Git**: Installed and configured (`git --version`)
- *(Optional)* **Docker & Docker Compose**: If running via containers (`docker --version`)

---

### Option A: Rapid Local Development (Zero-Config H2 Database)

This mode runs the Spring Boot backend with an embedded in-memory H2 database, requiring **no external database installation**.

#### Step 1: Clone the Repository
```bash
git clone https://github.com/LordCenk/ApplySmart.git
cd ApplySmart
```

#### Step 2: Start the Spring Boot Backend
Open a terminal in the project root:

**On Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd spring-boot:run -pl backend
```

**On Linux / macOS:**
```bash
chmod +x ./mvnw
./mvnw spring-boot:run -pl backend
```

> **Note**: The backend initializes on port `8080` with the `dev` profile. The H2 database is created automatically in memory with all tables pre-configured.

Verify backend startup:
- API Context: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/api/v1/swagger-ui.html`
- H2 Console: `http://localhost:8080/api/v1/h2-console`

#### Step 3: Start the React / Vite Frontend
Open a second terminal window:

```bash
cd frontend
npm install
npm run dev
```

The terminal will confirm:
```text
  VITE v5.2.11  ready in 240 ms

  ➜  Local:   http://localhost:3000/
  ➜  Network: use --host to expose
```

#### Step 4: Open in Browser
Visit **`http://localhost:3000`** in your browser. The application is ready to use.

---

### Option B: Containerized Full-Stack with Docker Compose (PostgreSQL)

Run the full stack (PostgreSQL 16, Spring Boot backend with OCR, and Vite frontend) in isolated Docker containers:

#### Step 1: Launch Containers
From the project root:
```bash
docker compose up --build
```

Docker Compose will automatically:
1. Start `applysmart-postgres` on port `5432` and apply `database/schema.sql` and `database/seed.sql`.
2. Compile and package the Spring Boot backend in `Dockerfile` with JRE 17 and Tesseract OCR.
3. Start the Vite React development server on port `3000`.

#### Step 2: Access Services
- **Web Application**: `http://localhost:3000`
- **Backend API**: `http://localhost:8080/api/v1`
- **Swagger Documentation**: `http://localhost:8080/api/v1/swagger-ui.html`
- **PostgreSQL**: `localhost:5432` (User: `postgres`, Password: `postgrespassword`, DB: `applysmart`)

#### Stop Containers
```bash
docker compose down
```
*(To remove database volumes as well, append `-v`)*

---

### Option C: Production Standalone Build & Run

To build an optimized production JAR bundle and static frontend distribution:

#### 1. Build the Frontend
```bash
cd frontend
npm install
npm run build
```
*Outputs compiled assets to `frontend/dist/`.*

#### 2. Package the Backend JAR
From the project root:
```bash
# Windows
.\mvnw.cmd clean package -DskipTests

# Linux / macOS
./mvnw clean package -DskipTests
```
*Creates the standalone executable JAR in `backend/target/applysmart-backend-0.0.1-SNAPSHOT.jar`.*

#### 3. Run the Production JAR
```bash
java -jar backend/target/applysmart-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```
*(Or specify `--spring.profiles.active=prod` with PostgreSQL credentials)*

---

## 🔑 Default Access URLs & Credentials

| Service | URL | Default Credentials / Parameters |
| :--- | :--- | :--- |
| **Frontend Application** | `http://localhost:3000` | *Built-in Instant Demo Mode or Register New Account* |
| **Backend REST API** | `http://localhost:8080/api/v1` | Bearer JWT Token in `Authorization` header |
| **Swagger UI / OpenAPI** | `http://localhost:8080/api/v1/swagger-ui.html` | *Publicly accessible in development* |
| **OpenAPI Spec (JSON)** | `http://localhost:8080/api/v1/api-docs` | *Publicly accessible* |
| **H2 Database Console** | `http://localhost:8080/api/v1/h2-console` | **Driver Class**: `org.h2.Driver`<br/>**JDBC URL**: `jdbc:h2:mem:applysmartdb`<br/>**User**: `sa`<br/>**Password**: *(leave blank)* |
| **Default Seed User** | N/A | **Email**: `jane.doe@example.com`<br/>**Password**: `Password123!` |

---

## 📡 REST API Reference & Endpoints

All backend endpoints are prefixed with the servlet context path: `/api/v1`.

### 1. Authentication (`/auth`)
| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/auth/register` | None | Register new user profile; returns JWT Bearer token |
| `POST` | `/auth/login` | None | Authenticate credentials; returns JWT token & user object |
| `GET` | `/auth/me` | JWT | Get authenticated user profile details |

### 2. Resume Ingestion & Parsing (`/resumes`)
| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/resumes/upload` | JWT | Upload resume (`.pdf`, `.docx`), parse text & skills, save to DB |
| `GET` | `/resumes` | JWT | List all resumes saved by the authenticated user |
| `GET` | `/resumes/{id}` | JWT | Fetch detailed resume metadata, extracted text, and skills |
| `PUT` | `/resumes/{id}/primary`| JWT | Set resume as the primary default resume |
| `DELETE`| `/resumes/{id}` | JWT | Delete resume record and delete physical file from storage |
| `POST` | `/resumes/parse` | None | Quick parse multipart file (returns preview without DB persistence) |
| `POST` | `/resumes/parse-text` | None | Quick parse raw text body (returns skills and sections without DB persistence) |

### 3. Target Job Postings (`/jobs`)
| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/jobs` | JWT | Create and parse a new target job description |
| `GET` | `/jobs` | JWT | List all saved job postings for current user |
| `GET` | `/jobs/{id}` | JWT | Get single job description by ID |
| `PUT` | `/jobs/{id}` | JWT | Update job details and requirements |
| `DELETE`| `/jobs/{id}` | JWT | Delete job posting |
| `POST` | `/jobs/parse` | None | Parse raw job posting text (extracts salary, requirements, skills) |

### 4. ATS Scoring & Match Engine (`/matches`)
| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/matches/calculate` | None | Calculate instant ATS score & gap analysis between two raw text inputs |
| `POST` | `/matches/evaluate` | JWT | Evaluate match between saved `resumeId` & `jobDescriptionId` and store result |
| `GET` | `/matches/{id}` | JWT | Retrieve previously calculated match breakdown by ID |
| `GET` | `/matches/resume/{resumeId}`| JWT | Get all match evaluations for a given resume |

### 5. Application Pipeline Tracker (`/applications`)
| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/applications` | JWT | Track new application (automatically schedules follow-up reminders) |
| `GET` | `/applications` | JWT | List tracked applications (optional filter: `?status=INTERVIEWING`) |
| `GET` | `/applications/{id}` | JWT | Get application record with linked resume and job posting |
| `PATCH`| `/applications/{id}/status` | JWT | Transition pipeline stage (`SAVED`, `APPLIED`, `INTERVIEWING`, `OFFERED`, `REJECTED`) |
| `DELETE`| `/applications/{id}` | JWT | Delete application from tracker |

### 6. Scheduled Reminders & Alerts (`/reminders`)
| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `GET` | `/reminders` | JWT | List user reminders (optional filter: `?status=PENDING`) |
| `PATCH`| `/reminders/{id}/complete` | JWT | Mark reminder alert as completed |
| `DELETE`| `/reminders/{id}` | JWT | Delete scheduled reminder |

### 7. Overview & Analytics (`/dashboard`, `/analytics`)
| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `GET` | `/dashboard/summary` | JWT | Pipeline counts, interview rate, average ATS score, upcoming alerts |
| `GET` | `/analytics` | JWT | Stage distribution, top missing skill gaps, response metrics |

---

## 📮 Postman API Collection

A complete, pre-configured Postman collection is included in the repository at:
[`postman/JobAutomation.postman_collection.json`](file:///d:/ApplySmart/postman/JobAutomation.postman_collection.json)

### Importing into Postman:
1. Open Postman.
2. Click **Import** (top left).
3. Select `postman/JobAutomation.postman_collection.json` from the repository.
4. The collection includes automatic token storage: logging in will automatically populate the `{{token}}` variable across all requests.

---

## ⚙️ Configuration & Environment Profiles

ApplySmart uses Spring Boot profile-based configuration:

| Profile | File | Primary Use Case | Database |
| :--- | :--- | :--- | :--- |
| `dev` *(Default)* | `application-dev.properties` | Local rapid development | H2 In-Memory (Zero installation) |
| `prod` | `application-prod.properties` | Production & Docker | PostgreSQL (Port 5432) |
| `test` | `application-test.properties` | Automated test suite execution | Isolated H2 Test Instance |

### Environment Variables

| Variable | Description | Default Value (dev) |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | Active configuration profile | `dev` |
| `SERVER_PORT` | Port for Spring Boot HTTP server | `8080` |
| `SPRING_DATASOURCE_URL` | JDBC database connection URL | `jdbc:h2:mem:applysmartdb;...` |
| `SPRING_DATASOURCE_USERNAME`| Database username | `sa` |
| `SPRING_DATASOURCE_PASSWORD`| Database password | *(empty)* |
| `APP_JWT_SECRET` | 256-bit secret key for signing JWTs | Base64-encoded secret |
| `APP_JWT_EXPIRATION_MS` | JWT token validity window in ms | `86400000` (24 Hours) |
| `SPRING_SERVLET_MULTIPART_MAX_FILE_SIZE` | Maximum single resume file upload | `25MB` |

---

## 🧪 Automated Testing & Build Verification

The repository includes a comprehensive integration and unit test suite covering the entire pipeline:

### Run Backend Tests
```bash
# Windows
.\mvnw.cmd test

# Linux / macOS
./mvnw test
```

### Verified Test Suites:
- `ApplySmartPipelineIntegrationTest`: Verifies end-to-end user registration, resume parsing, job creation, ATS scoring, application state transitions, and Quartz reminder generation.
- `JobDescriptionParserTest`: Validates regex extraction of salaries, requirements, and required skills from unformatted text.
- `AtsScoringServiceTest`: Validates weighted composite scoring (Skill Overlap + Cosine Keyword Similarity + Experience).
- `ResumeParserServiceTest`: Verifies contact information and skill extraction heuristics.

### Run Frontend Build Validation
```bash
cd frontend
npm run build
```
*Validates JSX compilation, module bundling, and CSS asset generation.*

---

## ❓ Troubleshooting & FAQs

### 1. Port 8080 or Port 3000 is already in use
- **Backend (8080)**: Run with an alternative port using `--server.port=8081` (and update `target` in `frontend/vite.config.js`).
- **Frontend (3000)**: Vite automatically suggests the next available port (e.g. `3001`), or configure via `server: { port: 3001 }` in `frontend/vite.config.js`.

### 2. Java version error (`UnsupportedClassVersionError` or `java: not found`)
- ApplySmart requires **Java 17 LTS**.
- Confirm your installed Java version:
  ```bash
  java -version
  ```
- Set your `JAVA_HOME` environment variable to point to your JDK 17 installation.

### 3. Tesseract OCR warnings on local machine
- The application will gracefully fall back to text-layer extraction via **Apache PDFBox** and **Apache Tika** if native Tesseract binaries are not installed on your host system.
- To enable full OCR for scanned paper documents locally:
  - **Ubuntu/Debian**: `sudo apt install tesseract-ocr`
  - **macOS**: `brew install tesseract`
  - **Windows**: Install [Tesseract for Windows](https://github.com/UB-Mannheim/tesseract/wiki) and add to system `PATH`.
  - In Docker, Tesseract is pre-installed automatically via the `Dockerfile`.

### 4. H2 Console shows "Database not found"
- When logging into `http://localhost:8080/api/v1/h2-console`, ensure the **JDBC URL** is set to:
  ```text
  jdbc:h2:mem:applysmartdb
  ```
- Leave the password field empty.

---

## 📄 License

This project is licensed under the terms of the [MIT License](LICENSE).

---

<p align="center">
  <b>ApplySmart</b> — Optimize resumes, bypass ATS filters, and land target engineering roles faster.
</p>
