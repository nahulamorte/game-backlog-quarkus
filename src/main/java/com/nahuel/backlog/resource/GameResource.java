package com.nahuel.backlog.resource;

import com.nahuel.backlog.dto.GameRequest;
import com.nahuel.backlog.dto.GameResponse;
import com.nahuel.backlog.entity.GameStatus;
import com.nahuel.backlog.service.GameService;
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
@Tag(name = "Games", description = "GestiÃ³n del backlog personal de videojuegos")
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
    @APIResponse(responseCode = "400", description = "ParÃ¡metro de filtro invÃ¡lido")
    public Response findByFilters(@QueryParam("status") GameStatus status, @QueryParam("title") String title) {
        return Response.ok(gameService.findGames(status, title)).build();
    }

    @POST
    @Operation(summary = "Crear un nuevo videojuego")
    @APIResponse(responseCode = "201", description = "Videojuego creado")
    @APIResponse(responseCode = "400", description = "Datos invÃ¡lidos en la solicitud")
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
    @APIResponse(responseCode = "400", description = "Datos invÃ¡lidos en la solicitud")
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
