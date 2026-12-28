# Game Backlog API (Quarkus)

API REST desarrollada en **Java 21** y **Quarkus** para gestionar un backlog personal de videojuegos: registro, actualización, eliminación, estados de progreso, calificación decimal (1.0 a 10.0), fechas de inicio/fin, búsqueda parcial por título y filtros combinables.

El proyecto fue diseñado aplicando buenas prácticas de arquitectura backend moderna, estándares **Jakarta EE**, manejo centralizado de errores, documentación **OpenAPI / Swagger UI** y pruebas de integración automatizadas con **`@QuarkusTest`** y **RestAssured**.

---

## Stack Tecnológico

- **Lenguaje & Build:** Java 21, Maven (con Maven Wrapper `mvnw`)
- **Framework:** Quarkus (`quarkus-rest`, `quarkus-rest-jackson`, `quarkus-arc`)
- **Persistencia:** Jakarta Persistence (JPA), Hibernate ORM with Panache (**Repository Pattern**)
- **Base de Datos:** H2 en memoria para desarrollo y testing (diseñada con SQL/HQL y tipos estándar para migrar a **PostgreSQL** cambiando solo configuración y driver)
- **Validación:** Hibernate Validator (Jakarta Bean Validation)
- **Documentación:** SmallRye OpenAPI & Swagger UI
- **Testing:** JUnit 5, `@QuarkusTest`, RestAssured & Hamcrest
- **Contenedores:** Dockerfiles provistos por Quarkus (`src/main/docker/Dockerfile.jvm`)

---

## Arquitectura y Decisiones de Diseño

La aplicación sigue una **arquitectura en capas** con separación estricta de responsabilidades bajo el paquete base `com.nahuel.backlog`:

```text
HTTP Request ──▶ GameResource (Jakarta REST / @Valid)
                      │
                      ▼
                 GameService (@ApplicationScoped / @Transactional / Reglas de dominio)
                   │        │
                   ▼        ▼
            GameMapper   GameRepository (PanacheRepository<Game>)
                                │
                                ▼
                           Game Entity (JPA / Hibernate) ──▶ H2 / PostgreSQL
```

### Estructura de paquetes

```text
src/main/java/com/nahuel/backlog/
├── dto/          # Contratos inmutables de entrada/salida (Java 21 records)
├── entity/       # Entidad JPA Game y enums de dominio (GameStatus, Platform)
├── exception/    # Excepciones de dominio, ErrorResponse y GlobalExceptionHandler
├── mapper/       # Conversión desacoplada entre DTOs y Entidad (GameMapper)
├── repository/   # Acceso a datos con Panache Repository Pattern (GameRepository)
├── resource/     # Capa HTTP REST y anotaciones OpenAPI (GameResource)
└── service/      # Lógica de negocio, validaciones de dominio y transacciones
```

### Aspectos técnicos destacados
- **Panache Repository Pattern:** Desacopla el modelo JPA (`Game`) de las consultas (`GameRepository`), manteniendo queries portables con `Parameters.with(...)` y `LOWER(...) LIKE LOWER(...)` compatibles con H2 y PostgreSQL.
- **DTOs con `record` de Java 21:** Nunca se exponen entidades JPA directamente en la API, protegiendo campos gestionados por el servidor (`gameId`, `createdAt`, `updatedAt`).
- **Modelo de datos robusto:** `BigDecimal` con `precision = 3, scale = 1` para calificaciones decimales exactas (`1.0` a `10.0`), `@Enumerated(EnumType.STRING)` en `GameStatus` y `Platform`, y auditoría automática mediante `@PrePersist` y `@PreUpdate`.
- **Validación en dos niveles:**
  - *Estructural:* Bean Validation (`@NotBlank`, `@NotNull`, `@DecimalMin`, `@DecimalMax`, `@Size`) activada con `@Valid`.
  - *De dominio:* Reglas de negocio en `GameService` (ej. rechazo de rangos donde `endDate < startDate`).
- **Manejo global de errores:** Centralizado en `GlobalExceptionHandler` mediante `@ServerExceptionMapper`, devolviendo un contrato uniforme `ErrorResponse` (`message`, `code`, `timestamp`, `errors`) para `400 Bad Request` y `404 Not Found`.
- **Perfiles de configuración:** Separación explícita entre configuración base segura (`validate`) y perfiles `%dev` / `%test` en `application.properties`.

---

## Endpoints REST (`/api/games`)

| Método | Ruta | Descripción | Respuesta éxito | Errores |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/games` | Crea un nuevo videojuego | `201 Created` (+ header `Location`) | `400 Bad Request` |
| `GET` | `/api/games` | Lista todos o filtra con `?status=...&title=...` | `200 OK` | `400 Bad Request` |
| `GET` | `/api/games/{id}` | Obtiene un videojuego por su ID | `200 OK` | `404 Not Found` |
| `PUT` | `/api/games/{id}` | Actualiza un videojuego existente | `200 OK` | `400`, `404` |
| `DELETE` | `/api/games/{id}` | Elimina un videojuego por su ID | `204 No Content` | `404 Not Found` |

### Ejemplo de payload (`POST /api/games`)

```json
{
  "title": "GTA Vice City",
  "platform": "PC",
  "status": "TERMINADO",
  "rating": 9.2,
  "notes": "Clásico absoluto con excelente ambientación.",
  "startDate": "2025-11-01",
  "endDate": "2025-12-30"
}
```

- **Valores de `status`:** `PENDIENTE` (por defecto si se omite), `EN_PROGRESO`, `TERMINADO`.
- **Valores de `platform`:** `PC`, `PS1`, `PS2`, `PS3`, `PS4`, `PS5`, `PSP`, `PS_VITA`, `XBOX_360`, `XBOX_ONE`, `XBOX_SERIES`, `NINTENDO_64`, `NINTENDO_DS`, `NINTENDO_3DS`, `NINTENDO_SWITCH`, `NINTENDO_SWITCH_2`, `GAME_BOY`, `GAME_BOY_ADVANCE`.

---

## Cómo ejecutar el proyecto

### Requisitos
- **Java 21** instalado (no requiere Maven global gracias al Maven Wrapper incluido).

### 1. Levantar en modo desarrollo (Live Coding)
```bash
# Windows (PowerShell)
.\mvnw.cmd quarkus:dev

# Linux / macOS
./mvnw quarkus:dev
```

Una vez iniciada la aplicación:
- **API Base:** `http://localhost:8080/api/games`
- **Swagger UI:** `http://localhost:8080/q/swagger-ui`
- **Quarkus Dev UI:** `http://localhost:8080/q/dev`

### 2. Ejecutar tests de integración
La suite (`GameResourceTest`) levanta la aplicación con `@QuarkusTest` sobre H2 en memoria (`%test`), limpia el estado antes de cada test y valida los 12 escenarios de CRUD, filtros combinados, validaciones y errores `400`/`404` con **RestAssured**:

```bash
# Windows (PowerShell)
.\mvnw.cmd clean test

# Linux / macOS
./mvnw clean test
```

### 3. Build y Docker (JVM)
```bash
.\mvnw.cmd package
docker build -f src/main/docker/Dockerfile.jvm -t game-backlog-quarkus .
docker run -i --rm -p 8080:8080 game-backlog-quarkus
```

---

## Migración a PostgreSQL

El proyecto está preparado para migrar de H2 a PostgreSQL sin modificar el código Java:
1. Reemplazar `quarkus-jdbc-h2` por `quarkus-jdbc-postgresql` en `pom.xml`.
2. Configurar en `application.properties` (o mediante variables de entorno `.env`):
   ```properties
   quarkus.datasource.db-kind=postgresql
   quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/game_backlog
   quarkus.datasource.username=${DB_USER}
   quarkus.datasource.password=${DB_PASSWORD}
   ```
