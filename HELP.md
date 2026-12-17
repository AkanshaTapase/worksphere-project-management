# WorkSphere: service map and learning path

This repository is a Maven multi-module application. The service boundaries are in place so the authentication, project, and task domains can be studied and run independently.

## Modules

| Module | Responsibility | Default port |
| --- | --- | ---: |
| `discovery-server` | Eureka registry; services register here and discover one another | 8761 |
| `api-gateway` | Public entry point; routes API calls to registered service instances | 8080 |
| `identity-service` | Login, JWT issuance/validation, invitation activation, employee/admin accounts | 8081 |
| `project-service` | Projects and project membership | 8082 |
| `task-service` | Project tasks and employee task updates | 8083 |

The three domain services use separate MySQL schemas: `worksphere_identity_db`, `worksphere_project_db`, and `worksphere_task_db`. Project and task data hold employee identifiers and snapshots, not JPA relations to identity-service tables. Services communicate through HTTP contracts.

## Request flow

1. The client logs in through `POST /api/auth/login` at the gateway. Identity validates credentials and returns a signed JWT.
2. The client sends that token as `Authorization: Bearer <token>` on subsequent gateway requests.
3. The gateway resolves the destination with Eureka and Spring Cloud LoadBalancer using `lb://IDENTITY-SERVICE`, `lb://PROJECT-SERVICE`, or `lb://TASK-SERVICE`.
4. Each domain service validates the JWT and applies role checks locally. The gateway is routing infrastructure, not the authorization boundary.
5. Project and task services call other services using OpenFeign. The Feign interceptor forwards the user's bearer token so the target service can validate it as well.
6. OpenFeign circuit breaker fallbacks and gateway circuit breakers return a temporary-unavailable response if a downstream dependency is failing.

## Account flows

- The first admin is created by setting `ADMIN_EMAIL` and `ADMIN_PASSWORD` before identity-service starts. The bootstrap is idempotent: it creates an admin only when that email is not already present. Use a password of at least 12 characters.
- Admins create employee accounts at `POST /api/admin/employees`. The current invitation flow is preserved: the response includes a one-time activation link that expires after 24 hours. The employee sets their password during activation.
- Employees and admins sign in through `POST /api/auth/login`. Employee profile and task operations are protected by role and ownership checks.

## Local setup

Create the three MySQL schemas before starting the app. Configure these environment variables in the shell used to run Maven:

- `DB_USERNAME`, `DB_PASSWORD`: shared database credentials (identity-service uses `root` for the username by default)
- `IDENTITY_DB_URL`, `PROJECT_DB_URL`, `TASK_DB_URL`: optional JDBC URL overrides
- `PROJECT_DB_PASSWORD`, `TASK_DB_PASSWORD`: optional per-service password overrides
- `JWT_SECRET`: Base64-encoded key that decodes to at least 32 bytes; use the same value in all three domain services
- `ADMIN_EMAIL`, `ADMIN_PASSWORD`: initial admin bootstrap credentials
- `EUREKA_DEFAULT_ZONE`: optional registry URL; defaults to `http://localhost:8761/eureka/`

Start the modules in separate terminals, in this order:

```sh
mvn -pl discovery-server spring-boot:run
mvn -pl identity-service spring-boot:run
mvn -pl project-service spring-boot:run
mvn -pl task-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

The gateway is available at `http://localhost:8080`; Eureka dashboard at `http://localhost:8761`. All client-facing APIs should go through the gateway.

## Learning sequence

1. **Authentication and authorization** — `identity-service` owns users, roles, employee profiles, password hashes, JWT creation, and invitation activation. Study `SecurityConfig`, `AuthenticationService`, and `AdminEmployeeService`.
2. **Admin and employee operations** — controllers define the API; services enforce business rules; repositories persist domain records. Employee routes should scope changes to the authenticated employee.
3. **Projects and tasks** — project-service owns project lifecycle and membership. Task-service owns task assignment and status. Their Feign DTOs are deliberately small service contracts.
4. **Service discovery and routing** — start with the Eureka client registration, then follow a gateway route from path predicate to `lb://` service ID.
5. **Resilience and scaling** — run a second instance of a domain service on another `SERVER_PORT`; Eureka and Spring Cloud LoadBalancer can route to healthy registered instances. Stop a dependency to observe circuit breaker behavior and fallback responses.

## Key API paths

- Identity: `/api/auth/**`, `/api/admin/employees/**`, `/api/employees/**`
- Projects: `/api/admin/projects/**`, `/api/employee/projects/**`
- Tasks: `/api/admin/tasks/**`, `/api/employee/tasks/**`

Actuator health and resilience endpoints are exposed for local development. Do not expose detailed health information or management endpoints publicly in a production deployment.
