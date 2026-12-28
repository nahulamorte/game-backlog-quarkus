package backlog.nahuel.backlog.resource;

import backlog.nahuel.backlog.dto.GameRequest;
import backlog.nahuel.backlog.dto.GameResponse;
import backlog.nahuel.backlog.entity.GameStatus;
import backlog.nahuel.backlog.service.GameService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import org.eclipse.microprofile.openapi.annotations.*;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.net.URI;


@ApplicationScoped
@Path("/api/games")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Games", description = "Gestión del backlog personal de videojuegos")
public class GameResource {
    private final GameService gameService;

    public GameResource(GameService gameService) {
        this.gameService = gameService;
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Encontrar un videojuego por su Id")
    @APIResponse(responseCode = "200", description = "Videojuego encontrado")
    @APIResponse(responseCode = "404", description = "Videojuego no encontrado")
    public Response findGameById(@PathParam("id") Long id) {
        return Response.ok(gameService.findGameById(id)).build();
    }

    @GET
    @Operation(summary = "Buscar un videojuego por el estado o su titulo o en su defecto todos los videojuegos registrados")
    @APIResponse(responseCode = "200", description = "Videojuego(s) encontrado(s)")
    @APIResponse(responseCode = "400", description = "Parámetro de filtro inválido")
    public Response findByFilters(@QueryParam("status") GameStatus status, @QueryParam("title") String title) {
        return Response.ok(gameService.findGames(status, title)).build();
    }

    @POST
    @Operation(summary = "Crear un nuevo videojuego")
    @APIResponse(responseCode = "201", description = "Videojuego creado")
    @APIResponse(responseCode = "400", description = "Datos inválidos en la solicitud")
    public Response create(@Valid GameRequest req, @Context UriInfo uriInfo) {
        GameResponse created = gameService.create(req);
        URI location = uriInfo.getAbsolutePathBuilder()
                .path(created.gameId().toString())
                .build();
        return Response.created(location).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Actualizar un videojuego")
    @APIResponse(responseCode = "200", description = "Videojuego actualizado")
    @APIResponse(responseCode = "400", description = "Datos inválidos en la solicitud")
    @APIResponse(responseCode = "404", description = "Videojuego no encontrado")
    public Response update(@PathParam("id") Long id,  @Valid GameRequest req) {
        return Response.ok(gameService.update(req, id)).build();
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Eliminar un videojuego")
    @APIResponse(responseCode = "204", description = "Videojuego eliminado")
    @APIResponse(responseCode = "404", description = "Videojuego no encontrado")
    public Response delete(@PathParam("id") Long id) {
        gameService.delete(id);
        return Response.noContent().build();
    }
}
