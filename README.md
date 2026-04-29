# 💼 Job Portal with Resume Scoring Engine

![Java](https://img.shields.io/badge/Java-17-orange?logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen?logo=springboot)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-Notifications-black?logo=apachekafka)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue?logo=postgresql)
![JUnit5](https://img.shields.io/badge/JUnit5-Tested-green?logo=junit5)

A full-featured job portal backend with role-based dashboards for Candidates and Recruiters. Features an automated resume scoring engine that ranks candidates by skill match, experience signals, and certification keywords — with Kafka-driven real-time notifications on every status change.

---

## 🏗️ Architecture

```
CANDIDATE                          RECRUITER
    │                                  │
    ▼                                  ▼
POST /apply/{jobId}           POST /jobs (create)
    │                         GET  /applications/job/{id} (ranked by score)
    ▼                         PATCH /applications/{id}/status
[ApplicationService]
    │
    ├──► [ResumeScoringEngine]
    │     • Skill match scoring (0–70 pts)
    │     • Experience keyword bonus (0–20 pts)
    │     • Certification bonus (0–10 pts)
    │     • Auto-shortlist if score >= 70
    │
    ├──► [PostgreSQL]  (Applications, Jobs, Users)
    │
    └──► [Kafka Producer]
          application-events ──► analytics pipeline
          notification-events ──► [NotificationConsumer]
                                  (candidate email/SMS simulation)
```

---

## ✨ Features

| Feature | Detail |
|---|---|
| **Resume Scoring** | Scores resume 0–100 based on skill match, experience keywords, certifications |
| **Auto-Shortlisting** | Candidates scoring 70+ are automatically shortlisted |
| **Duplicate Prevention** | One application per candidate per job — enforced at service + DB level |
| **Role-Based Dashboards** | CANDIDATE (apply, track), RECRUITER (post, rank, review), ADMIN |
| **Ranked Applicant List** | Recruiter sees candidates sorted by resume score descending |
| **Kafka Notifications** | Status changes trigger real-time Kafka events → candidate notification |
| **Job Search** | Full-text search across title, skills, and location |
| **JUnit 5 Tests** | 6 test cases covering scoring engine edge cases |
| **Swagger UI** | Full API docs at `/swagger-ui.html` |

---

## 🛠️ Tech Stack

- **Java 17** + **Spring Boot 3.2**
- **Spring Security** — JWT auth, RBAC with `@PreAuthorize`
- **Apache Kafka** — Async notification pipeline for application status events
- **PostgreSQL** — Primary DB with custom indexes for job search and ranking
- **JUnit 5 + Mockito** — Unit tests for scoring engine with edge cases
- **Swagger / OpenAPI 3** — Interactive API documentation
- **Docker & Docker Compose** — One-command local setup

---

## 🚀 Getting Started

```bash
git clone https://github.com/PRIYANSH-TOMAR/job-portal.git
cd job-portal
docker-compose up --build

# App:     http://localhost:8082
# Swagger: http://localhost:8082/swagger-ui.html
```

---

## 📡 API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register as CANDIDATE or RECRUITER |
| POST | `/api/auth/login` | Login and receive JWT |

### Jobs
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/jobs` | RECRUITER | Post a new job with required skills |
| GET | `/api/jobs/search?keyword=java` | All | Search jobs by keyword |
| GET | `/api/jobs/my-postings` | RECRUITER | My posted jobs |

### Applications
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/applications/apply/{jobId}` | CANDIDATE | Apply with resume text + skills |
| GET | `/api/applications/my` | CANDIDATE | My applications + scores |
| GET | `/api/applications/job/{jobId}` | RECRUITER | All applicants ranked by score |
| PATCH | `/api/applications/{id}/status` | RECRUITER | Shortlist / Reject / Offer |

---

## 🧮 Resume Scoring — How It Works

```
Final Score = Skill Match Score (0–70) + Experience Bonus (0–20) + Cert Bonus (0–10)
```

**Skill Match (0–70 points)**
```
score = (matched_skills / required_skills) × 70
```

**Experience Keywords Bonus (+2 pts each, max 20)**
Keywords: `production`, `deployed`, `architected`, `optimized`, `led`, `scalable`, `enterprise`...

**Certification Keywords Bonus (+5 pts each, max 10)**
Keywords: `aws certified`, `spring certified`, `kubernetes certified`...

**Auto-Shortlist:** Score ≥ 70 → application status automatically set to SHORTLISTED

### Example
```
Job requires: java, spring-boot, kafka, postgresql, redis (5 skills)
Candidate has: java, spring-boot, kafka (3/5 matched)
Resume mentions: "deployed production microservices" (exp bonus: +4)

Base: (3/5) × 70 = 42
Exp:  +4
Total: 46 → UNDER_REVIEW (below 70 threshold)
```

---

## 🧪 Running Tests

```bash
mvn test
```

Test coverage includes:
- ✅ Perfect skill match → high score
- ✅ Zero skill match → low score
- ✅ Production keywords → bonus points applied
- ✅ Score never exceeds 100
- ✅ Partial match → proportional score
- ✅ Matched skills accuracy

---

## 📁 Project Structure

```
src/main/java/com/priyansh/jobportal/
├── controller/    # JobController, ApplicationController
├── dto/           # JobPortalDTOs (all request/response classes)
├── entity/        # User, Job, Application (JPA entities)
├── exception/     # PortalException, GlobalExceptionHandler
├── kafka/         # ApplicationEvent, Producer, NotificationConsumer
├── repository/    # JobRepository, ApplicationRepository (custom queries)
├── service/       # JobService, ApplicationService, ResumeScoringEngine
└── config/        # SecurityConfig, SwaggerConfig

src/test/java/com/priyansh/jobportal/
└── service/       # ResumeScoringEngineTest (6 JUnit 5 test cases)
```

---

## 🙋 Author

**Priyansh Tomar**
- LinkedIn: [linkedin.com/in/priyansh-tomar](https://linkedin.com/in/priyansh-tomar-753430201)
- GitHub: [github.com/PRIYANSH-TOMAR](https://github.com/PRIYANSH-TOMAR)
