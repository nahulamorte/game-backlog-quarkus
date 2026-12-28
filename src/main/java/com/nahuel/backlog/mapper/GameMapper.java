package com.nahuel.backlog.mapper;

import com.nahuel.backlog.dto.GameRequest;
import com.nahuel.backlog.dto.GameResponse;
import com.nahuel.backlog.entity.Game;
import com.nahuel.backlog.entity.GameStatus;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GameMapper {

    public Game toEntity(GameRequest request) {
        Game entity = new Game();

        updateEntity(entity, request);

        return entity;
    }

    public GameResponse toResponse(Game game) {
        return new GameResponse(
                game.getGameId(),
                game.getTitle(),
                game.getPlatform(),
                game.getStatus(),
                game.getRating(),
                game.getNotes(),
                game.getStartDate(),
                game.getEndDate(),
                game.getCreatedAt(),
                game.getUpdatedAt()
        );
    }

    public void updateEntity(Game entity, GameRequest request) {
        entity.setTitle(request.title());
        if(request.status() != null) {entity.setStatus(request.status());}
        entity.setPlatform(request.platform());
        entity.setRating(request.rating());
        entity.setNotes(request.notes());
        entity.setStartDate(request.startDate());
        entity.setEndDate(request.endDate());
    }
}
