# Task Manager (Spring Boot + JPA + PostgreSQL + Docker Compose)

REST API for a task / to-do list with full CRUD, saved in PostgreSQL.

## Run it (needs only Docker Desktop)

```bash
docker compose up --build        # first time: builds app image, starts Postgres + app
docker compose up                # later runs
docker compose down              # stop (data is kept in the pgdata volume)
docker compose down -v           # stop AND delete the data
```

App: http://localhost:8080  ·  Postgres: localhost:5432 (db `taskdb`, user `taskuser`, pass `taskpass`)

## Run without Docker for the app (Java 17+, Maven)

```bash
docker compose up db             # only the database
mvn spring-boot:run              # app uses localhost:5432 by default
mvn test                         # tests use in-memory H2, no DB needed
```

## Try the API

```bash
# CREATE
curl -X POST localhost:8080/api/tasks -H "Content-Type: application/json" \
  -d '{"title":"Learn JPA","description":"Entities and repositories","priority":"HIGH","dueDate":"2026-12-20"}'

# READ all / one / filtered / to-do list / search
curl localhost:8080/api/tasks
curl localhost:8080/api/tasks/1
curl "localhost:8080/api/tasks?status=IN_PROGRESS"
curl localhost:8080/api/tasks/todo
curl "localhost:8080/api/tasks/search?q=jpa"

# UPDATE (full) and UPDATE (status only)
curl -X PUT localhost:8080/api/tasks/1 -H "Content-Type: application/json" \
  -d '{"title":"Learn JPA well","status":"IN_PROGRESS","priority":"HIGH"}'
curl -X PATCH "localhost:8080/api/tasks/1/status?value=DONE"

# DELETE
curl -X DELETE localhost:8080/api/tasks/1
```

Windows PowerShell: use `curl.exe` instead of `curl`, or use Postman.

## Look inside the database

```bash
docker exec -it taskmanager-db psql -U taskuser -d taskdb -c "SELECT id,title,status,created_at FROM tasks;"
```

## Request flow

```
HTTP request -> Controller -> Service -> Repository (Spring Data JPA) -> Hibernate -> PostgreSQL
```

| Layer | File | Job |
|---|---|---|
| Entity | `model/Task.java` | Maps a Java class to the `tasks` table |
| Repository | `repository/TaskRepository.java` | Database access, no SQL written |
| Service | `service/TaskService.java` | Business logic + transactions |
| Controller | `controller/TaskController.java` | HTTP endpoints (REST) |
| DTO | `dto/TaskRequest.java` | Input shape + validation |
| Exceptions | `exception/` | Clean 404 / 400 JSON errors |
| Config | `application.properties` | DB connection, Hibernate settings |
| Docker | `Dockerfile`, `docker-compose.yml` | Package and run app + DB together |

## Interview questions you should be able to answer

**JPA / Hibernate**
- *JPA vs Hibernate?* JPA is the specification (interfaces/annotations); Hibernate is the implementation Spring Boot uses by default.
- *What does `@Entity` do?* Marks the class as a table-mapped object. `@Id` = primary key, `@GeneratedValue` = DB generates it.
- *Why `EnumType.STRING`?* ORDINAL stores 0,1,2, so reordering the enum silently corrupts data.
- *What is `JpaRepository`?* An interface that gives CRUD + paging + sorting; Spring creates the implementation at runtime.
- *How do derived queries work?* Spring parses the method name: `findByStatusOrderByCreatedAtDesc` becomes a WHERE + ORDER BY.
- *What is dirty checking?* Inside a transaction, Hibernate tracks changes to loaded entities and issues UPDATE on commit, so `update()` needs no explicit `save()`.
- *What does `ddl-auto=update` do?* Hibernate creates/alters tables automatically. Good for dev; production uses Flyway/Liquibase with `validate`.
- *`save()` on new vs existing?* No id -> INSERT; id exists -> UPDATE (merge).
- *Lazy vs eager?* Not used here (no relationships), but know it: lazy loads related data on first access, eager loads immediately; N+1 problem is the classic pitfall.

**Spring**
- *Why a service layer?* Keeps business logic and transactions out of controllers.
- *`@Transactional`?* Wraps the method in a DB transaction: all-or-nothing, rollback on RuntimeException.
- *Constructor vs field injection?* Constructor is preferred: immutable, testable, no reflection needed.
- *Why DTOs?* Do not expose entities directly; control what clients send/receive; validate input.
- *PUT vs PATCH?* PUT replaces the whole resource; PATCH changes part of it (we use it for status).
- *Status codes used?* 201 on create, 200 read/update, 204 delete, 404 missing, 400 invalid.

**Docker**
- *Image vs container?* Image = blueprint; container = running instance.
- *Why Docker Compose?* Defines and runs multi-container apps (app + DB) from one YAML file.
- *How does the app find the DB?* Compose puts both on one network; the service name `db` is its hostname. That is why the URL uses `db`, not `localhost`.
- *What is a volume?* Persistent storage outside the container so DB data survives restarts.
- *What is `depends_on` + healthcheck for?* `depends_on` alone only waits for the container to start; the healthcheck waits until Postgres is ready.
- *Why a multi-stage Dockerfile?* Build with the full Maven+JDK image, run on a small JRE image: smaller and safer.
