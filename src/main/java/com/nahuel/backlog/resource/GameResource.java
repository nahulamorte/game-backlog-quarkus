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

import java.net.URI;


@ApplicationScoped
@Path("/api/games")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GameResource {
    private final GameService gameService;

    public GameResource(GameService gameService) {
        this.gameService = gameService;
    }

    @GET
    @Path("/{id}")
    public Response findGameById(@PathParam("id") Long id) {
        return Response.ok(gameService.findGameById(id)).build();
    }

    @GET
    public Response findByFilters(@QueryParam("status") GameStatus status, @QueryParam("title") String title) {
        return Response.ok(gameService.findGames(status, title)).build();
    }

    @POST
    public Response create(@Valid GameRequest req, @Context UriInfo uriInfo) {
        GameResponse created = gameService.create(req);
        URI location = uriInfo.getAbsolutePathBuilder()
                .path(created.gameId().toString())
                .build();
        return Response.created(location).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id,  @Valid GameRequest req) {
        return Response.ok(gameService.update(req, id)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        gameService.delete(id);
        return Response.noContent().build();
    }
}
