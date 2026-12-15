# DevConnect API — Lab 01 (Group B)

Complete REST API for **Developer** and **Project** modules built on the `DevConnectGroupB` starter using Spring Boot, Spring Data JPA (PostgreSQL), layered architecture (`Controller -> Service -> Repository`), and DTOs at API boundaries.

---

## 1. Local Setup & Database Configuration

### Prerequisites
* **Java 17** (or compatible JDK targeting Java 17)
* **PostgreSQL** running on `localhost:5432`
* **Maven Wrapper** (`.\mvnw.cmd` on Windows / `./mvnw` on macOS/Linux)

### Database Setup
Run in `psql` (as `postgres`):
```sql
CREATE USER devconnect_b WITH PASSWORD 'your_password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
GRANT ALL PRIVILEGES ON DATABASE "devconnectB" TO devconnect_b;
```

Optional sample skills for testing `skillIds` and skill-based search (run inside `devconnectB`):
```sql
INSERT INTO skills (name, category) VALUES
  ('Java', 'Backend'),
  ('Spring Boot', 'Backend'),
  ('React', 'Frontend');
```

### Credentials (Never Committed to Git)
Create a `.env` file in the project root (gitignored) or export `DB_PASSWORD` in your environment:
```env
DB_PASSWORD=your_password
```
`application.properties` loads it via:
```properties
spring.config.import=optional:file:.env[.properties]
spring.datasource.password=${DB_PASSWORD:}
```

### Run the Application
```powershell
.\mvnw.cmd spring-boot:run
```
Server runs on `http://localhost:8080`. Hibernate (`ddl-auto=update`) creates `developers`, `skills`, `developer_skills`, `projects`, and `project_members`.

---

## 2. API Endpoints

### Health
* `GET /health` — plain text health check
* `GET /api/v1/status` — service status JSON

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Request Body | Responses |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | `CreateDeveloperRequest` | `201 Created`, `400`, `404`, `409` |
| `GET` | `/api/v1/developers` | — | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | — | `200 OK`, `404` |
| `GET` | `/api/v1/developers/search?skill=` | — | `200 OK` |
| `GET` | `/api/v1/developers/{id}/projects` | — | `200 OK`, `404` |
| `PUT` | `/api/v1/developers/{id}` | `UpdateDeveloperRequest` | `200 OK`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | `PatchDeveloperRequest` | `200 OK`, `400`, `404`, `409` |
| `DELETE` | `/api/v1/developers/{id}` | — | `204 No Content`, `404` |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Request Body | Responses |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | `CreateProjectRequest` | `201 Created`, `400`, `404` |
| `GET` | `/api/v1/projects` | — | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | — | `200 OK`, `404` |
| `GET` | `/api/v1/projects/search?skill=` | — | `200 OK` |
| `GET` | `/api/v1/projects/developer/{developerId}` | — | `200 OK`, `404` |
| `PUT` | `/api/v1/projects/{id}` | `UpdateProjectRequest` | `200 OK`, `400`, `404` |
| `PATCH` | `/api/v1/projects/{id}` | `PatchProjectRequest` | `200 OK`, `400`, `404` |
| `DELETE` | `/api/v1/projects/{id}` | — | `204 No Content`, `404` |

---

## 3. DTO Contracts & Update Semantics

### Developer DTOs
* **`CreateDeveloperRequest` / `UpdateDeveloperRequest` (`PUT`):**
  * Required: `name`, `email`, `phoneNumber`, `bio`
  * Optional: `city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `skillIds` (`List<Long>`)
* **`PatchDeveloperRequest` (`PATCH`):** All fields optional (`name`, `email`, `phoneNumber`, `bio`, `city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `skillIds`).
* **`DeveloperResponse`:** `developerId`, `name`, `email`, `phoneNumber`, `bio`, `city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `skills` (`List<String>`), `ownedProjectIds` (`List<Long>`), `enrolledProjectIds` (`List<Long>`), `createdAt`, `updatedAt`.

### Project DTOs
* **`CreateProjectRequest`:** `title` (required), `description` (required), `status` (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED` — defaults to `OPEN`), `ownerId` (required `Long`).
* **`UpdateProjectRequest` (`PUT`):** All 4 fields (`title`, `description`, `status`, `ownerId`) required.
* **`PatchProjectRequest` (`PATCH`):** All 4 fields optional.
* **`ProjectResponse`:** `projectId`, `title`, `description`, `status`, `ownerId`, `ownerName`, `members` (`List<MemberSummary>` with `developerId`, `developerName`, `memberRole`, `joinedAt`), `createdAt`, `updatedAt`.

### Full Update (`PUT`) vs. Partial Update (`PATCH`) Behavior
* **`PUT`:** Replaces all editable fields on the entity. Any omitted optional field on `UpdateDeveloperRequest` (e.g. `city`, `linkedInURL`, `yearsOfExperience`) overwrites the previous value with `null` (and `skillIds` replaces the skill list). Server-managed `developerId`, `projectId`, `createdAt`, and `members` are preserved.
* **`PATCH`:** Only non-null fields in the JSON payload are applied. **Both omitted fields and explicit `null` values in JSON deserialize to `null` on the DTO and leave the existing database value unchanged.** Sending an explicit blank string (`""`) for required text fields (`name`, `email`, `phoneNumber`, `bio`, `title`, `description`) returns `400 Bad Request`.

---

## 4. Postman Verification & Checklist

Import the included collection: [`postman/DevConnect_Lab01.postman_collection.json`](postman/DevConnect_Lab01.postman_collection.json)

### Request Checklist
- [ ] `POST /api/v1/developers` creates a developer (`201 Created`) and assigns server-generated `developerId` + `createdAt`.
- [ ] Duplicate `email` / `phoneNumber` returns `409 Conflict`.
- [ ] `GET /api/v1/developers` and `GET /api/v1/developers/{id}` return `DeveloperResponse` (no circular recursion).
- [ ] `GET /api/v1/developers/999` returns `404 Not Found`.
- [ ] `PUT /api/v1/developers/{id}` performs full replacement; `PATCH /api/v1/developers/{id}` updates only supplied fields.
- [ ] `GET /api/v1/developers/search?skill=Java` (matching) vs `?skill=Rust` (non-matching) returns expected results.
- [ ] `POST /api/v1/projects` creates a project (`201 Created`) linked to `ownerId`; unknown `ownerId` returns `404`.
- [ ] `GET /api/v1/projects`, `GET /api/v1/projects/{id}`, `PUT`, `PATCH`, `DELETE`, and `GET /api/v1/projects/search?skill=...` work as expected.
- [ ] `GET /api/v1/developers/{id}/projects` and `GET /api/v1/projects/developer/{developerId}` return projects for that developer.
- [ ] Restart the Spring Boot app and run `GET /api/v1/developers` and `GET /api/v1/projects` to confirm data persists in PostgreSQL.
