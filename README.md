# DevConnect — Lab 01 (Group A)

Spring Boot REST API for **Developers** and **Projects**. Each endpoint goes from the HTTP request
through a service and Spring Data JPA to PostgreSQL and back. The API boundary uses DTOs only.

- **Group:** A
- **Starter:** `github.com/ayushsharmasst/DevConnect-2` (packages, entity model and layered structure kept)
- **Stack:** Java 17+, Spring Boot 4.1, Spring Data JPA / Hibernate, PostgreSQL

```
controller/   HTTP only: binds path/query/body, delegates, returns DTOs
service/      business rules, duplicate checks, relationship resolution (+ SkillResolver)
mapper/       entity <-> DTO conversion, called only from services
repository/   JpaRepository + derived queries + JPQL
dto/          request/response contracts (developer/, project/)
model/        JPA entities (Developer, Project, Skill, ProjectMember)
exception/    custom exceptions + GlobalExceptionHandler (404 / 409 / 400)
```

---

## Setup

### 1. Database (PostgreSQL)

```sql
CREATE USER devconnect WITH PASSWORD 'choose-a-password';
CREATE DATABASE devconnect OWNER devconnect;
```

Tables are created by Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

### 2. Credentials (not committed)

`application.properties` reads the connection from environment variables:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/devconnect` |
| `DB_USERNAME` | `devconnect` |
| `DB_PASSWORD` | *(none, you must set it)* |

### 3. Run

```bash
export DB_PASSWORD='choose-a-password'
./mvnw spring-boot:run
# health check
curl http://localhost:8080/health
```

The app listens on `http://localhost:8080`.

---

## Endpoints

### Developers: `/api/v1/developers`

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/developers` | `CreateDeveloperRequestDTO` | 201 `DeveloperResponseDTO` | 400 invalid, 409 duplicate email/phone |
| GET | `/api/v1/developers?page=0&size=20&sortBy=name&order=asc` | none | 200 `PageResponseDTO<DeveloperResponseDTO>` | 400 bad sort/page |
| GET | `/api/v1/developers/{id}` | none | 200 `DeveloperResponseDTO` | 404 |
| PUT | `/api/v1/developers/{id}` | `UpdateDeveloperRequestDTO` | 200 `DeveloperResponseDTO` | 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | `PatchDeveloperRequestDTO` | 200 `DeveloperResponseDTO` | 400, 404, 409 |
| GET | `/api/v1/developers/search?skill=Java` | none | 200 `List<DeveloperResponseDTO>` (`[]` if none) | 400 missing skill |

`sortBy` accepts `id`, `name`, `email`, `yearsOfExperience` or `createdAt`. `order` accepts `asc` or `desc`. `size` must be between 1 and 100.
This list endpoint keeps the starter's paged response.

### Projects: `/api/v1/projects`

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/projects` | `CreateProjectRequestDTO` | 201 `ProjectResponseDTO` | 400, 404 unknown `ownerId`, 409 duplicate title for owner |
| GET | `/api/v1/projects` | none | 200 `List<ProjectResponseDTO>` | none |
| GET | `/api/v1/projects/{id}` | none | 200 `ProjectResponseDTO` | 404 |
| PUT | `/api/v1/projects/{id}` | `UpdateProjectRequestDTO` | 200 `ProjectResponseDTO` | 400, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | `PatchProjectRequestDTO` | 200 `ProjectResponseDTO` | 400, 404, 409 |
| GET | `/api/v1/projects/search?skill=Java` | none | 200 `List<ProjectResponseDTO>` (`[]` if none) | 400 |
| GET | `/api/v1/projects/developers/{id}` | none | 200 `List<ProjectResponseDTO>` (`[]` if none) | 404 unknown developer |

**Projects by developer** returns every project the developer **owns** (`Project.owner`) or is a
**member** of (`Project.members -> ProjectMember.developer`). It uses one JPQL query with
`SELECT DISTINCT ... LEFT JOIN p.members`, so no project appears twice.

Every error has the same JSON shape (`ErrorResponseDTO`): `status`, `error`, `message`, `path` and `timestamp`.
For field validation failures it also has an `errors` map.

---

## Request / response contracts

Skills and tech stacks are sent as **skill names**, for example `["Java", "Spring Boot"]`.
`SkillResolver` trims each name, removes duplicates case-insensitively and reuses an existing
`Skill` row through `SkillRepository` (also case-insensitively). An unknown name becomes a new
`Skill` with category `General`.
Clients never send or receive `id`, `createdAt` or `updatedAt` in requests. The server sets them,
and any such field in a request body is ignored.

### Developer

**`CreateDeveloperRequestDTO`** (POST)

| Field | Type | Rules |
|---|---|---|
| `name` | string | required, 2–100 chars |
| `email` | string | required, valid email, unique |
| `phoneNumber` | string | required, E.164 (`+919876543210`), unique |
| `bio` | string | required, ≤ 2000 chars |
| `githubUrl` | string | optional, URL |
| `linkedInUrl` | string | optional, URL |
| `yearsOfExperience` | number | required, 0–60 |
| `skills` | string[] | optional (default `[]`) |

**`UpdateDeveloperRequestDTO`** (PUT, full replacement) has the same fields, but **`skills` is required**.
A full replacement has to state the final skill list. Optional fields that are omitted or `null`
(`githubUrl`, `linkedInUrl`) are **cleared**. `id` and `createdAt` are preserved, and `updatedAt` is refreshed.

**`PatchDeveloperRequestDTO`** (PATCH, partial): every field is optional, with the same format rules.

**`DeveloperResponseDTO`**: `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`,
`githubUrl`, `linkedinUrl`, `skills` (sorted names), `activeProjectCount` (number of projects owned),
`createdAt`, `updatedAt`. It contains no project collections and no `Skill` entities.

### Project

**`CreateProjectRequestDTO`** (POST)

| Field | Type | Rules |
|---|---|---|
| `projectTitle` | string | required, 2–150 chars, unique per owner (case-insensitive) |
| `description` | string | required, ≤ 2000 chars |
| `githubUrl` | string | optional, URL |
| `ownerId` | number | required, must be an existing developer id (resolved through `DeveloperRepository`) |
| `techStack` | string[] | optional (default `[]`) |

On create, the owner is also saved as a `ProjectMember` with role `OWNER`.

**`UpdateProjectRequestDTO`** (PUT, full replacement) contains `projectTitle`, `description` and
`techStack` (all required) and `githubUrl` (cleared when omitted or `null`).
**There is no `ownerId`**: ownership is fixed when the project is created, so this contract differs from create.
`id`, `owner` and `createdAt` are preserved.

**`PatchProjectRequestDTO`** (PATCH, partial): `projectTitle`, `description`, `githubUrl` and `techStack`, all optional.

**`ProjectResponseDTO`**: `id`, `projectTitle`, `description`, `githubUrl`,
`owner` (`DeveloperSummaryDTO`: `id`, `name`, `email`), `techStack` (sorted names),
`members` (`ProjectMemberSummaryDTO`: `developerId`, `developerName`, `role`, `joinedAt`), `createdAt`.
Related records appear only as IDs or bounded summaries, never as nested entity graphs.

### PATCH null handling (both modules)

| What the client sends | Effect |
|---|---|
| field omitted | unchanged |
| field explicitly `null` | **unchanged**. JSON `null` is treated as "not sent", so PATCH never nulls a column. |
| `""` for an optional URL (`githubUrl`, `linkedInUrl`) | value **cleared** (stored as `null`) |
| `""` or blank for a required text field (`name`, `email`, `phoneNumber`, `bio`, `projectTitle`, `description`) | **400**, because required fields cannot be cleared |
| `skills` / `techStack` = `[]` | all skills removed |
| `skills` / `techStack` = `[...]` | list replaced |

### Duplicate and relationship rules

- Developer `email` and `phoneNumber` are unique. A clash on create, PUT or PATCH returns **409**. Updating a developer to its own current value is allowed.
- A developer cannot own two projects with the same title (case-insensitive). A clash returns **409**. Different owners may reuse a title.
- An unknown `ownerId` on project create returns **404**.
- Projects for an unknown developer return **404**. A known developer with no projects returns **200 `[]`**.
- A search with no matches returns **200 `[]`**, not 404.

---

## Fixes made to the starter

- `ProjectMember.developer` and `ProjectMember.project` were annotated `@ManyToMany` with a `@JoinColumn`. That mapping is invalid and stops the app from starting. Both are now `@ManyToOne`.
- `DeveloperRepository.getDeveloperBySkill` compared `LOWER(s)` (the entity) instead of `LOWER(s.name)`. It now searches by skill name.
- Removed a broken native query (`findByEmailAndPhoneNumber` returned a `COUNT(*)` as a `Developer` and used column names that don't exist).
- `Developer.getActiveProjectCount()` threw a NullPointerException for new developers. It is now null-safe.
- `Project.setTechStack` appended instead of replacing, which broke PUT and PATCH. Added `Developer.setSkills` with replace semantics.
- `createDeveloper` never saved `yearsOfExperience`. It now does.
- `GlobalExceptionHandler` turned every error into a 500. Not-found now returns 404, duplicates 409, and bad input 400. The validation `errors` map is filled in.
- The database password is no longer committed. It is read from environment variables.
- `spring.jpa.open-in-view=false`. Entities become DTOs inside `@Transactional` service methods.

---

## Verification performed

All checks were run against a real PostgreSQL 16 database with the app running. The same scenarios are in the Postman collection.

**Developers**
- [x] Create returns 201 and a DTO with only the contract fields. Skills are de-duplicated and sorted. A client-sent `id` or `createdAt` is ignored.
- [x] Retrieve by id returns 200. An unknown id returns 404, and a non-numeric id returns 400.
- [x] List (paged, sorted by name and by createdAt desc) returns 200. An invalid `sortBy` returns 400.
- [x] PUT replaces all fields, clears an omitted optional URL, replaces skills, keeps `id` and `createdAt`, and refreshes `updatedAt`.
- [x] PATCH `{bio}` changes only `bio`, and every other field is unchanged. Explicit `null` leaves a field unchanged, `""` clears an optional URL, `skills: []` clears skills, and a blank `name` returns 400.
- [x] Duplicate email or phone on create, PUT or PATCH returns 409. Re-sending your own email is allowed.
- [x] Skill search: a match is case-insensitive and returns no duplicates. No match returns `[]`, and a missing `skill` returns 400.
- [x] Validation failure returns 400 with the `errors` map. Malformed JSON returns 400.

**Projects**
- [x] Create returns 201. The owner appears as a summary and as an `OWNER` member. Existing skills are reused regardless of case.
- [x] Duplicate title for the same owner returns 409. The same title for a different owner returns 201. An unknown `ownerId` returns 404, and a missing `ownerId` returns 400.
- [x] List returns 200. Get by id returns 200, and an unknown id returns 404.
- [x] Skill search: a match returns only the matching projects. No match returns `[]`.
- [x] Projects by developer returns owned and member projects without duplicates. A developer with none gets `[]`, and an unknown developer gets 404.
- [x] PUT replaces title, description and tech stack, clears `githubUrl`, and keeps owner, `id` and `createdAt`. A title clash returns 409, and an unknown id returns 404.
- [x] PATCH `{description}` leaves the other fields unchanged, and `techStack: null` leaves it unchanged. A title clash returns 409, a blank title returns 400, and an unknown id returns 404.

**Persistence**
- [x] After stopping and restarting the application, the developer, the project and the projects-by-developer results are identical. Rows were also confirmed in the `developers`, `projects`, `skills`, `developer_skills`, `project_tech_stack` and `project_members` tables.
- [x] No response contains recursive relationships or entity-only fields.
- [x] The Postman collection passes when run with newman against an empty database (27 requests, 29 assertions, 0 failures).

---

## Postman

Import `postman/DevConnect-GroupA.postman_collection.json` and run it in order against an empty
database with the Collection Runner. Requests store `developerId`, `developer2Id` and `projectId` as collection
variables, and each request asserts its expected status. `baseUrl` defaults to `http://localhost:8080`.

## Incomplete work / out of scope

- No DELETE endpoints (not required by the lab).
- No endpoint to add non-owner members to a project. The projects-by-developer query already includes membership, so it will cover such members once that endpoint exists.
- Ownership transfer is not supported: PUT and PATCH on a project cannot change the owner.
- No authentication (out of scope). Bean Validation annotations from the starter are kept on request DTOs, though the lab does not require them.
