# DevConnect · Group C

Spring Boot and PostgreSQL API for developer profiles, projects, skills, and project memberships. The API accepts and returns DTOs and uses Spring Data JPA for persistence.

## Local setup

Use JDK 17 and PostgreSQL. The Maven wrapper is included.

1. Create a PostgreSQL role named `devconnect_c` and a database named `devconnectc` owned by that role. For a new local database, run the following in `psql` as a PostgreSQL administrator.

   ```sql
   CREATE ROLE devconnect_c LOGIN;
   \password devconnect_c
   CREATE DATABASE devconnectc OWNER devconnect_c;
   ```

2. Set `SPRING_DATASOURCE_PASSWORD` in the shell running the app. Enter the local password interactively in zsh.

   ```zsh
   read -s 'SPRING_DATASOURCE_PASSWORD?PostgreSQL password: '
   export SPRING_DATASOURCE_PASSWORD
   ```

3. Start the API. The starter's PostgreSQL URL is `jdbc:postgresql://localhost:5432/devconnectc`. Use the optional `SPRING_DATASOURCE_URL` and `SPRING_DATASOURCE_USERNAME` environment variables for a different instance. Hibernate creates or updates the local schema.

   ```sh
   ./mvnw spring-boot:run
   ```

   If port 8080 is in use, run `SERVER_PORT=8081 ./mvnw spring-boot:run` and use that port in the requests.

## Upgrade an existing Group C database

If you already ran the starter or Developer-only version, stop the app and run the following one-time migration. Use the same database, port, and user configured in your application.

```sh
psql -v ON_ERROR_STOP=1 -h localhost -U devconnect_c -d devconnectc -f sql/upgrade-project-members.sql
```

The starter mapped the `project_members` table twice. The migration removes the required constraint on the unused join column and preserves existing records. It is safe to run again and has no effect on a fresh database.

## Endpoints

| Method | Path | Successful result |
|---|---|---|
| POST | `/api/v1/developers` | 201 with the created profile |
| GET | `/api/v1/developers` | 200 with profile list |
| GET | `/api/v1/developers/{id}` | 200 with a profile |
| PUT | `/api/v1/developers/{id}` | 200 with the replaced profile |
| PATCH | `/api/v1/developers/{id}` | 200 with the updated profile |
| GET | `/api/v1/developers/search?skill=Java` | 200 with profiles having the named skill |
| POST | `/api/v1/projects` | 201 with the created project |
| GET | `/api/v1/projects` | 200 with project list |
| GET | `/api/v1/projects/{projectId}` | 200 with a project |
| PUT | `/api/v1/projects/{projectId}` | 200 with the replaced project |
| PATCH | `/api/v1/projects/{projectId}` | 200 with the updated project |
| GET | `/api/v1/projects/search?skill=Java` | 200 with projects matching a skill name or tech stack skill |
| GET | `/api/v1/projects/developer/{developerId}` | 200 with projects the developer owns or belongs to |

Skill matching uses case-insensitive exact names. Empty lists and searches return `[]`. A missing target profile or project, or a missing developer in the projects-by-developer route, returns 404. Invalid fields or references in a write return 400. Duplicate developer emails, phone numbers and project membership entries return 409.

## Request and response fields

| Resource | Required for POST and PUT | Optional write fields | Additional response fields |
|---|---|---|---|
| Developer | `name`, `email`, `phoneNumber`, `bio` | `city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skillIds` | `id`, `createdAt`, `updatedAt` |
| Project | `projectTitle`, `projectDescription`, `projectOwnerId` | `gitHubUrl`, `skills`, `techStackIds`, `members` | `projectId`, `projectCreatedAt`, each member's `joinedAt` |

- Developer `skillIds` and Project `techStackIds` are lists of existing Skill IDs. Project `skills` is a list of skill names.
- Project `projectOwnerId` references an existing developer. Each member has `developerId` and a `role` of `ADMIN`, `MENTOR`, or `MEMBER`.
- PUT replaces the writable fields. Optional scalar fields omitted from PUT become null. Omitted or null collections become empty.
- PATCH changes supplied, non-null fields. Omitted fields and explicit null values preserve the stored value. A supplied array replaces the whole collection. Use an empty array to clear it. Use PUT to clear an optional scalar.
- IDs and timestamps are managed by the server. Updating an existing project member's role preserves their original `joinedAt`.

## Verification

The Java 17 build and all 13 API operations passed against PostgreSQL 16 on an upgraded Group C schema. The checks covered the one-time migration, duplicate inputs, unknown references, membership removal, and the preservation of omitted PATCH fields.

Run the [API request checklist](api-checks.http) with an HTTP client that supports `.http` files, or copy the requests into Postman. It covers both modules, nonmatching searches, missing IDs, and applicable conflicts. Restart the application and retrieve the same IDs to verify persistence. After an update, a follow-up GET should show the expected fields and retaining the original ID and creation timestamp.
