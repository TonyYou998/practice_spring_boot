# Spring Boot and Docker: quick notes

- A local Git repository is usually identified by its folder name; a GitHub repository gets its name when created on GitHub. `git init` alone creates no GitHub repository.

## Database and schema

- In MySQL, **database** and **schema** are commonly used to mean the same thing.
- In `docker-compose.yml`, `MYSQL_DATABASE: springboot_db` asks the MySQL image to create a database named `springboot_db` during its first initialization.
- This creates the database, but it does not create application tables. Tables need to come from SQL scripts/migrations or JPA entity schema generation.
- This project has no JPA entities yet, so there are no application tables to create at this point.

## MySQL Docker environment variables

- `MYSQL_ROOT_PASSWORD` sets the password for MySQL's built-in `root` account.
- `MYSQL_USER` and `MYSQL_PASSWORD` create a separate application account. `MYSQL_USER` must be a non-root name, for example `springboot`; the official MySQL image does not allow `MYSQL_USER: root`.
- Keep the database name, username, and password consistent with Spring Boot's datasource configuration.
- These initialization variables are applied when MySQL initializes an empty data directory. This project mounts `./data` at `/var/lib/mysql`, so an existing `./data` folder keeps its existing database state; changing the variables later does not recreate the database or reset accounts.

Example Compose environment for a local development database:

```yaml
environment:
  MYSQL_ROOT_PASSWORD: 1234
  MYSQL_DATABASE: springboot_db
  MYSQL_USER: springboot
  MYSQL_PASSWORD: 1234
```

## Spring Boot datasource

The JDBC URL should include the database name, for example:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/springboot_db
    username: springboot
    password: 1234
```

The Compose port mapping `3307:3306` means connect to port `3307` from the host machine; MySQL listens on `3306` inside the container/network.

## Run locally

Start the database from the folder containing `docker-compose.yml`:

```powershell
docker compose up -d
```

Run Spring Boot from the project folder containing `pom.xml`:

```powershell
mvn spring-boot:run
```

Stop the Compose services with `docker compose down`. The database files remain in `./data`.

- `Unknown database 'name'` means the selected MySQL database does not exist. `MYSQL_DATABASE` initializes it only when the data directory is empty; with an existing `./data`, create it in MySQL or point Spring's JDBC URL at an existing database.
- Spring Boot documents five `ddl-auto` values: `none` (no schema management), `validate` (check schema, don't change it), `update` (add/update schema from entities), `create` (drop and recreate schema at startup), and `create-drop` (also drop it at shutdown). Use `update` for local learning, `validate` when migrations manage the schema, and migrations rather than `update` in production. For a non-embedded MySQL database, Boot defaults to `none` unless configured.

## Spring Boot basics

- `server.servlet.context-path: /api/v1` prefixes every endpoint. Keep that prefix out of `@RequestMapping` paths to avoid duplication.
- `@Entity` marks a Java class for JPA/Hibernate mapping to a database table. Use `@Id` to mark its primary key. Table creation depends on Hibernate settings or migrations.
- `@Id` marks the entity's primary key: the column that uniquely identifies each database row. `@GeneratedValue` can let the database generate IDs.
- `@GeneratedValue(strategy = GenerationType.UUID)` tells JPA/Hibernate to generate a UUID primary key instead of using an auto-increment number; use a `UUID` field:

  ```java
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  ```
- Jakarta Persistence 3.1 has five `GenerationType` values: `AUTO` (provider chooses), `IDENTITY` (database identity/auto-increment), `SEQUENCE` (database sequence), `TABLE` (generator table), and `UUID` (generated UUID). This project uses Spring Boot 3.2.2, which supports `UUID`.
- Hibernate's default UUID identifier generator creates random UUID version 4 values. Hibernate can be configured for a time-based version 1 UUID instead.
- UUIDv4 is random and does not encode creation time. UUIDv7 puts a Unix-millisecond timestamp first and uses the remaining bits for uniqueness, so values sort roughly by creation time and may improve database index locality; it also reveals approximate creation time.
- `LocalDate` (`java.time.LocalDate`) represents a calendar date without a time or time zone, such as `2026-10-30`. Create one with `LocalDate.now()` or `LocalDate.of(2026, 10, 30)`; JPA commonly maps it to SQL `DATE`.
- JavaBean getters/setters expose private fields through methods such as `getUsername()` and `setUsername(String username)`. For `GenerationType.UUID`, use a `UUID` or `String` ID field, not `long`.
- DTOs (data transfer objects) commonly use getters/setters so Spring/Jackson can bind request JSON to their fields.
- `UserCreationRequest` JSON uses its property names; `dob` should be an ISO date (`YYYY-MM-DD`):

  ```json
  {
    "username": "jane",
    "password": "example-password",
    "firstName": "Jane",
    "lastName": "Doe",
    "dob": "2000-05-20"
  }
  ```
- `@Repository` marks a persistence-layer component and enables database exception translation. For Spring Data, an interface extending `JpaRepository` is automatically registered, so `@Repository` is usually unnecessary.
- `JpaRepository<Entity, ID>` provides ready-made database operations such as save, find, delete, sorting, and paging. Example: `interface UserRepository extends JpaRepository<User, UUID> {}`.
- Common Spring dependency injection styles are constructor, setter, and field injection. Constructor injection is generally preferred for required dependencies; setter injection suits optional ones. Field injection uses `@Autowired` directly on a field and is generally less testable.
- Injection examples (assuming `UserRepository` is a Spring bean): constructor injection passes it in the constructor (no `@Autowired` needed for one constructor); setter injection puts `@Autowired` on a setter; field injection puts `@Autowired` on the field. Prefer constructor injection.
- `@Autowired` asks Spring to provide a matching bean dependency. Spring usually matches by type; if multiple beans match, use `@Qualifier` or mark one `@Primary`.
- When multiple beans share a type, `@Primary` marks the default choice; `@Qualifier("beanName")` selects a specific one at an injection point. Example: mark `EmailNotificationService` with `@Primary`, then use `AlertService(@Qualifier("smsNotificationService") NotificationService service)` to explicitly inject SMS instead.
- In Spring MVC, `@PathVariable` binds a value from a URL path such as `/users/{id}`. `@PathParam` is the equivalent annotation from JAX-RS, not Spring MVC; Spring MVC commonly uses `@RequestParam` for query values such as `?id=123`.
- A path-variable endpoint needs both a route placeholder (`@GetMapping("/{id}")`) and a matching parameter (`@PathVariable UUID id`). The `JpaRepository` ID type must match the entity's `@Id` type; return 404 when no record exists.
