package backlog.nahuel.backlog.resource;

import backlog.nahuel.backlog.dto.GameRequest;
import backlog.nahuel.backlog.entity.GameStatus;
import backlog.nahuel.backlog.entity.Platform;
import backlog.nahuel.backlog.repository.GameRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class GameResourceTest {

    @Inject
    GameRepository gameRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        gameRepository.deleteAll();
    }

    private Long createGame(GameRequest request) {
        return given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/games")
                .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getLong("gameId");
    }

    // --- US-09: CRUD ---

    @Test
    void shouldCreateGame() {
        GameRequest req = new GameRequest(
                "The Legend of Zelda: Breath of the Wild",
                Platform.NINTENDO_SWITCH,
                GameStatus.PENDIENTE,
                null,
                "Pendiente de empezar",
                null,
                null
        );

        given()
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/api/games")
                .then()
                .statusCode(201)
                .header("Location", containsString("/api/games/"))
                .body("gameId", notNullValue())
                .body("title", equalTo("The Legend of Zelda: Breath of the Wild"))
                .body("platform", equalTo("NINTENDO_SWITCH"))
                .body("status", equalTo("PENDIENTE"))
                .body("createdAt", notNullValue());
    }

    @Test
    void shouldDefaultStatusToPendienteWhenStatusIsNull() {
        GameRequest req = new GameRequest(
                "Hollow Knight",
                Platform.PC,
                null,
                null,
                null,
                null,
                null
        );

        given()
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/api/games")
                .then()
                .statusCode(201)
                .body("status", equalTo("PENDIENTE"));
    }

    @Test
    void shouldListAllGames() {
        createGame(new GameRequest("GTA III", Platform.PS2, GameStatus.TERMINADO, new BigDecimal("8.5"), null, null, null));
        createGame(new GameRequest("Elden Ring", Platform.PC, GameStatus.EN_PROGRESO, null, null, null, null));

        given()
                .when()
                .get("/api/games")
                .then()
                .statusCode(200)
                .body("$", hasSize(2));
    }

    @Test
    void shouldGetGameById() {
        Long id = createGame(new GameRequest(
                "GTA Vice City",
                Platform.PC,
                GameStatus.TERMINADO,
                new BigDecimal("9.2"),
                "Clásico absoluto",
                LocalDate.of(2025, 11, 1),
                LocalDate.of(2025, 12, 30)
        ));

        given()
                .when()
                .get("/api/games/{id}", id)
                .then()
                .statusCode(200)
                .body("gameId", equalTo(id.intValue()))
                .body("title", equalTo("GTA Vice City"))
                .body("platform", equalTo("PC"))
                .body("status", equalTo("TERMINADO"))
                .body("rating", equalTo(9.2f));
    }

    @Test
    void shouldUpdateGame() {
        Long id = createGame(new GameRequest(
                "Hades",
                Platform.PC,
                GameStatus.EN_PROGRESO,
                null,
                null,
                LocalDate.of(2026, 1, 10),
                null
        ));

        GameRequest updated = new GameRequest(
                "Hades",
                Platform.PC,
                GameStatus.TERMINADO,
                new BigDecimal("9.5"),
                "Increíble jugabilidad",
                LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 2, 1)
        );

        given()
                .contentType(ContentType.JSON)
                .body(updated)
                .when()
                .put("/api/games/{id}", id)
                .then()
                .statusCode(200)
                .body("gameId", equalTo(id.intValue()))
                .body("status", equalTo("TERMINADO"))
                .body("rating", equalTo(9.5f))
                .body("notes", equalTo("Increíble jugabilidad"))
                .body("endDate", equalTo("2026-02-01"));
    }

    @Test
    void shouldDeleteGame() {
        Long id = createGame(new GameRequest("Celeste", Platform.PC, GameStatus.PENDIENTE, null, null, null, null));

        given()
                .when()
                .delete("/api/games/{id}", id)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/api/games/{id}", id)
                .then()
                .statusCode(404);
    }

    // --- US-10: Filtros, Validaciones y Errores ---

    @Test
    void shouldFilterGamesByStatus() {
        createGame(new GameRequest("Bloodborne", Platform.PS4, GameStatus.TERMINADO, new BigDecimal("9.8"), null, null, null));
        createGame(new GameRequest("Sekiro", Platform.PC, GameStatus.PENDIENTE, null, null, null, null));
        createGame(new GameRequest("Dark Souls", Platform.PC, GameStatus.TERMINADO, new BigDecimal("9.0"), null, null, null));

        given()
                .queryParam("status", "TERMINADO")
                .when()
                .get("/api/games")
                .then()
                .statusCode(200)
                .body("$", hasSize(2))
                .body("status", everyItem(equalTo("TERMINADO")));
    }

    @Test
    void shouldSearchGamesByTitleCaseInsensitive() {
        createGame(new GameRequest("The Legend of Zelda", Platform.NINTENDO_SWITCH, GameStatus.PENDIENTE, null, null, null, null));
        createGame(new GameRequest("ZELDA: Tears of the Kingdom", Platform.NINTENDO_SWITCH, GameStatus.EN_PROGRESO, null, null, null, null));
        createGame(new GameRequest("God of War", Platform.PS4, GameStatus.TERMINADO, new BigDecimal("9.0"), null, null, null));

        given()
                .queryParam("title", "zelda")
                .when()
                .get("/api/games")
                .then()
                .statusCode(200)
                .body("$", hasSize(2));
    }

    @Test
    void shouldFilterGamesByStatusAndTitleCombined() {
        createGame(new GameRequest("GTA III", Platform.PS2, GameStatus.TERMINADO, new BigDecimal("8.0"), null, null, null));
        createGame(new GameRequest("GTA III", Platform.PC, GameStatus.PENDIENTE, null, null, null, null));
        createGame(new GameRequest("Hades", Platform.PC, GameStatus.TERMINADO, new BigDecimal("9.5"), null, null, null));

        given()
                .queryParam("status", "TERMINADO")
                .queryParam("title", "gta")
                .when()
                .get("/api/games")
                .then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].title", equalTo("GTA III"))
                .body("[0].platform", equalTo("PS2"))
                .body("[0].status", equalTo("TERMINADO"));
    }

    @Test
    void shouldReturn404WhenGameNotFound() {
        given()
                .when()
                .get("/api/games/{id}", 9999L)
                .then()
                .statusCode(404)
                .body("code", equalTo(404))
                .body("message", notNullValue())
                .body("timestamp", notNullValue());

        GameRequest req = new GameRequest("Test", Platform.PC, GameStatus.PENDIENTE, null, null, null, null);
        given()
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .put("/api/games/{id}", 9999L)
                .then()
                .statusCode(404)
                .body("code", equalTo(404));

        given()
                .when()
                .delete("/api/games/{id}", 9999L)
                .then()
                .statusCode(404)
                .body("code", equalTo(404));
    }

    @Test
    void shouldReturn400WhenValidationFails() {
        GameRequest invalidReq = new GameRequest(
                "   ",
                null,
                GameStatus.PENDIENTE,
                new BigDecimal("11.5"),
                null,
                null,
                null
        );

        given()
                .contentType(ContentType.JSON)
                .body(invalidReq)
                .when()
                .post("/api/games")
                .then()
                .statusCode(400)
                .body("code", equalTo(400))
                .body("errors", not(empty()));
    }

    @Test
    void shouldReturn400WhenEndDateIsBeforeStartDate() {
        GameRequest invalidDatesReq = new GameRequest(
                "Persona 5 Royal",
                Platform.PS5,
                GameStatus.TERMINADO,
                new BigDecimal("9.7"),
                null,
                LocalDate.of(2026, 5, 10),
                LocalDate.of(2026, 5, 1)
        );

        given()
                .contentType(ContentType.JSON)
                .body(invalidDatesReq)
                .when()
                .post("/api/games")
                .then()
                .statusCode(400)
                .body("code", equalTo(400))
                .body("message", notNullValue());
    }
}
