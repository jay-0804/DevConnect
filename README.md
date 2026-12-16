# DevConnect - Lab 01 (Group B)

Spring Boot API for Developer and Project management built on the Group B starter (`DevConnectGroupB`) using DTOs, service-layer mapping, and PostgreSQL with Spring Data JPA.

## Group & Setup

- Group: B (`github.com/ayushsharmasst/DevConnectGroupB` starter)
- Prerequisites: Java 17+, PostgreSQL running on `localhost:5432`

Create the local database and user in `psql` or pgAdmin:
```sql
CREATE USER devconnect_b WITH PASSWORD 'your_local_password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```

Database passwords are not stored in `src/main/resources/application.properties`. Pass them via environment variables (or a git-ignored `application-local.properties`):
```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/devconnectB"
$env:DB_USERNAME="devconnect_b"
$env:DB_PASSWORD="your_local_password"
.\mvnw.cmd spring-boot:run
```

## Endpoints

### Skills (`/api/v1/skills`)
- `POST /api/v1/skills` - Create a skill (`201 Created`, `409 Conflict` if duplicate)
- `GET /api/v1/skills` - List all skills (`200 OK`, `204 No Content` if empty)

### Developers (`/api/v1/developers`)
- `POST /api/v1/developers` - Create developer (`201 Created`, `409 Conflict` on duplicate email/phone/URL)
- `GET /api/v1/developers` - List all developers (`200 OK`, `204 No Content` if empty)
- `GET /api/v1/developers/{id}` - Get developer by ID (`200 OK`, `404 Not Found`)
- `PUT /api/v1/developers/{id}` - Full update (`200 OK`, `404 Not Found`, `409 Conflict`)
- `PATCH /api/v1/developers/{id}` - Partial update (`200 OK`, `404 Not Found`, `409 Conflict`)
- `GET /api/v1/developers/search?skill=...&name=...&count=...` - Search by skill with optional name and count (`200 OK`, `204 No Content`)

### Projects (`/api/v1/projects`)
- `POST /api/v1/projects` - Create project (`201 Created`, `404 Not Found` if owner missing, `409 Conflict` if duplicate title for owner)
- `GET /api/v1/projects` - List all projects (`200 OK`, `204 No Content` if empty)
- `GET /api/v1/projects/{id}` - Get project by ID (`200 OK`, `404 Not Found`)
- `GET /api/v1/projects/developer/{developerId}` - Get projects owned or joined by developer (`200 OK`, `204 No Content`, `404 Not Found` if developer missing)
- `GET /api/v1/projects/search?skill=...` - Search projects by skill (`200 OK`, `204 No Content`)
- `PUT /api/v1/projects/{id}` - Full update (`200 OK`, `404 Not Found`, `409 Conflict`)
- `PATCH /api/v1/projects/{id}` - Partial update (`200 OK`, `404 Not Found`, `409 Conflict`)
- `DELETE /api/v1/projects/{id}` - Delete project (`204 No Content`, `404 Not Found`)

## DTO Fields & PUT vs PATCH

- `CreateDeveloperRequestDTO` / `UpdateDeveloperRequestDTO`: `name`, `email`, `phoneNumber`, `bio`, `city` (optional), `yearsOfExperience`, `gitHubUrl` (optional), `linkedInUrl` (optional), `skillIds` (optional `List<Long>`).
- `PatchDeveloperRequestDTO`: Same fields, all optional.
- `DeveloperResponseDTO`: `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (`List<String>`), `ownedProjectIds` (`List<Long>`), `createdAt`, `updatedAt`.
- `CreateProjectRequestDTO` / `UpdateProjectRequestDTO`: `title`, `description`, `status` (defaults to `OPEN` on create if omitted), `ownerId`, `skillIds` (optional `List<Long>`).
- `PatchProjectRequestDTO`: Same fields, all optional.
- `ProjectResponseDTO`: `projectId`, `title`, `description`, `status`, `ownerId`, `ownerName`, `skills` (`List<String>`), `memberCount`, `createdAt`, `updatedAt`.

**PUT vs PATCH**:
- `PUT` replaces all mutable fields from the request DTO while preserving server-managed IDs (`developerId`/`projectId`) and `createdAt`.
- `PATCH` updates only non-null fields. Because Jackson sets both omitted fields and explicit JSON `null` values to `null` on Java DTOs, explicit `null` values are ignored and leave existing values unchanged.

## Postman & Checks Performed

Import `DevConnect_Lab01.postman_collection.json` to run the request checklist.

Verified against local PostgreSQL 18.4 (`devconnectB`):
- Ran `.\mvnw.cmd package` (`DevConnectApplicationTests` passed: 1/1 test, `BUILD SUCCESS`, 30 source files compiled).
- Tested `POST`/`GET` for `/api/v1/skills` (`201`, `200`).
- Tested Developer create (`201`), duplicate email (`409`), list (`200`), get by ID (`200`), unknown ID `999` (`404`), `PUT` (`200`), `PATCH` (`200`, untouched fields preserved), and skill search (`200` matching, `204` non-matching).
- Tested Project create (`201`), unknown owner (`404`), duplicate title (`409`), list (`200`), get by ID (`200`), unknown ID (`404`), projects by developer (`200` and `404`), skill search (`200` and `204`), `PUT` (`200`), `PATCH` (`200`), and `DELETE` (`204` -> `404`).
- Restarted `DevConnect-0.0.1-SNAPSHOT.jar` and confirmed updated Developer and Project records persisted in PostgreSQL (`200 OK`).
- Incomplete/out-of-scope note: `ProjectMember` enrollment endpoints were not part of Lab 01 (`memberCount` stays `0` unless member rows exist).
