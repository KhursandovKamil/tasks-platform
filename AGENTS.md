# tasks-platform

Multi-module Spring Boot platform (Maven, Java 27). The root `pom.xml` aggregates all modules; runnable profiles are `apigateway`, `taskservice`, `userservice`, `notificationservice` (each builds `common` + the service and starts it with `spring-boot:run`).

## Services and purposes

| Module | Package root | Port | Purpose |
|--------|--------------|------|---------|
| `common` | `kamil.dev.common` | — | Shared library: `BaseEntity` (`id`, `inserted_on`, `updated_on`), HTTP DTOs, `ErrorResponse`, `GlobalExceptionHandler`. Dependency of every service. |
| `apigateway` | `kamil.dev.apigateway` | 8080 | Entry point. Spring Cloud Gateway routes: `/users/**` -> userservice (8081), `/tasks/**` -> taskservice (8082), `/notifications/**` -> notificationservice (8083). CORS for `http://localhost:3000`. |
| `taskservice` | `kamil.dev.taskservice` | 8082 | Task CRUD against the `tasks` table (DB `tasks_db`). Exposes `POST/GET/PUT/DELETE /tasks`. |
| `userservice` | `kamil.dev.userservice` | 8081 | User CRUD against the `users` table (DB `users_db`). Exposes `POST/GET/PUT/DELETE /users`. |
| `notificationservice` | `kamil.dev.notificationservice` | 8083 | Notifications placeholder. |

Common build commands (from repo root):
- `mvn install -pl common,userservice -DskipTests` — compile/install common + userservice
- `mvn -P apigateway` — build common + apigateway and start apigateway
- `mvn -P userservice` — same for userservice
- `mvn -P taskservice` — same for taskservice
- `mvn -P notificationservice` — same for notificationservice

## Layering and naming conventions (follow these when adding features)

Package layout inside a service (`kamil.dev.<servicename>`):

- `api` — REST controllers (`XxxController`)
- `domain` — business services (`XxxService`)
- `domain.db` — JPA entity, MapStruct mapper, Spring Data repository (`XxxEntity`, `XxxEntityMapper`, `XxxRepository`)
- DTOs live in `common` under `kamil.dev.common.http.<entity>` (e.g. `kamil.dev.common.http.task`, `kamil.dev.common.http.user`); a delete-response DTO may be kept in the service's `api` package (see `TaskDeleteDTO` / `UserDeleteDTO`)

### 1. Entity (`domain.db.XxxEntity`)

- `public class XxxEntity extends BaseEntity` — `BaseEntity` supplies `id` (PK, sequence), `insertedOn`, `updatedOn` mapped to `id`, `inserted_on`, `updated_on`.
- `@Table(name = "xxx")`; columns in **snake_case** (`@Column(name = "first_name", ...)`), Java fields in **camelCase** (`firstName`).
- Lombok: `@Getter @Setter @AllArgsConstructor @NoArgsConstructor @SuperBuilder`; class-level Javadoc `/** XxxEntity */`.

Example (`users` table):

```java
@Entity
@Table(name = "users")
public class UserEntity extends BaseEntity {
    @Column(name = "first_name", nullable = false, updatable = true)
    private String firstName;
    @Column(name = "last_name", nullable = false, updatable = true)
    private String lastName;
    @Column(name = "email", nullable = false, updatable = true, unique = true)
    private String email;
}
```

### 2. Repository (`domain.db.XxxRepository`)

```java
@Repository
public interface XxxRepository extends JpaRepository<XxxEntity, Long> {
}
```

### 3. Mapper (`domain.db.XxxEntityMapper`)

MapStruct interface, SPRING component model, ignore unmapped targets:

```java
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface XxxEntityMapper {
    XxxEntity toEntity(XxxCreateDTO dto);
    XxxDTO toDTO(XxxEntity entity);
    List<XxxDTO> toDTOs(List<XxxEntity> entities);
}
```

Build config required (copy from `taskservice/pom.xml`): `mapstruct` dependency + `maven-compiler-plugin` with annotation processor paths `lombok`, `lombok-mapstruct-binding`, `mapstruct-processor`, plus `spring-boot-maven-plugin`.

### 4. Service (`domain.XxxService`)

- `@Service @Slf4j @AllArgsConstructor`; fields: repository + mapper.
- Methods: `createXxx(CreateDTO)`, `findXxxById(Long)`, `findXxxs()`, `updateXxx(UpdateDTO)`, `deleteXxx(Long)`.
- Missing entity: `EntityNotFoundException("Xxx not found: " + id)` via a private `findEntityById` helper; `GlobalExceptionHandler` (from `common`) maps it to HTTP 404.
- Set `insertedOn`/`updatedOn` (`LocalDateTime.now()`) on create/update.

### 5. Controller (`api.XxxController`)

- `@RestController @RequestMapping("/xxx") @RequiredArgsConstructor @Slf4j`.
- Endpoints: `POST /`, `GET /{id}`, `GET /`, `PUT /{id}`, `DELETE /{id}`.
- Request bodies use `@RequestBody @Valid <XxxCreateDTO|XxxUpdateDTO>`; responses return the DTO records; delete returns `new XxxDeleteDTO(id)`.
- Query parameters use `@RequestParam` with Jakarta validation annotations (`@Positive`, `@NotNull`, etc.) as much as possible.
- `GlobalExceptionHandler` (from `common`) handles `ConstraintViolationException` and `MethodArgumentTypeMismatchException`, returning HTTP 400 with descriptive messages.

### 6. DTOs (`common/src/main/java/kamil/dev/common.http.<entity>`)

Java records:

- `XxxCreateDTO` — `@NotNull @NotEmpty` on required fields, `@Email` for email.
- `XxxDTO` — response incl. `id` and `insertedOn`/`updatedOn`.
- `XxxUpdateDTO` — `@NotNull Long id` plus updatable fields.
- `XxxDeleteDTO` (optional, service `api` package) — `public record XxxDeleteDTO(Long id)`.

### 7. Service application class

Annotate the `@SpringBootApplication` class with `@Import(GlobalExceptionHandler.class)` and `@Import(QueryParamConverters.class)` and configure `application.yaml`:

```java
@SpringBootApplication
@Import({GlobalExceptionHandler.class, UserClient.class, QueryParamConverters.class})
public class XxxServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(XxxServiceApplication.class, args);
    }
}
```

`QueryParamConverters` (in `common`) provides reusable `Converter<String, Long>` beans — e.g. converting query param `"null"` to Java `null` for optional `Long` params like `assigneeId`. Import it in every service application class.

```yaml
server:
  port: <port>

spring:
  datasource:
    driver-class-name: org.postgresql.Driver
    username: postgres
    password: root
    url: jdbc:postgresql://localhost:5432/<db-name>
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

### 8. Agents config files
Include AGENTS.md with the basic info about the service.
CLAUDE.md should only contain @AGENTS.md reference.
