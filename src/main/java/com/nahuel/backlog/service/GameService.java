package com.nahuel.backlog.service;

import com.nahuel.backlog.dto.GameResponse;
import com.nahuel.backlog.entity.GameStatus;
import com.nahuel.backlog.exception.InvalidGameDataException;
import com.nahuel.backlog.repository.GameRepository;
import com.nahuel.backlog.dto.GameRequest;
import com.nahuel.backlog.entity.Game;
import com.nahuel.backlog.exception.GameNotFoundException;
import com.nahuel.backlog.mapper.GameMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class GameService {

    private final GameRepository gameRepository;
    private final GameMapper gameMapper;

    public GameService (GameRepository gameRepository, GameMapper gameMapper){
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
    }

    @Transactional
    public GameResponse create(GameRequest req){
        validateDates(req.startDate(), req.endDate());

        Game game = gameMapper.toEntity(req);
        gameRepository.persist(game);

        return gameMapper.toResponse(game);
    }

    @Transactional
    public GameResponse update(GameRequest req, Long id){
        validateDates(req.startDate(), req.endDate());

        Game game = gameRepository.findByIdOptional(id).orElseThrow(() -> new GameNotFoundException("El juego que busca no existe"));
        gameMapper.updateEntity(game, req);

        return gameMapper.toResponse(game);
    }

    public GameResponse findGameById(Long id){
        Game game = gameRepository.findByIdOptional(id).orElseThrow(() -> new GameNotFoundException("El juego solicitado no existe"));

        return gameMapper.toResponse(game);

    }

    public List<GameResponse> findAll(){

        List<Game> games = gameRepository.findAll().list();

        List<GameResponse> responses = new ArrayList<>();
        for (Game game : games){
            GameResponse response = gameMapper.toResponse(game);
            responses.add(response);
        }
        return responses;
    }

    public List<GameResponse> findGames(GameStatus status, String title){
        boolean hasStatus = false;
        boolean hasTitle = false;

        if (status != null){ hasStatus = true; }
        if (title != null && !title.isBlank()){ hasTitle = true; }

        List<Game> games = new ArrayList<>();

        if(hasTitle && hasStatus){
            games = gameRepository.findByStatusAndTitle(status, title);
        } else if (hasTitle && !hasStatus){
            games = gameRepository.searchByTitle(title);
        } else if (!hasTitle && hasStatus){
            games = gameRepository.findByStatus(status);
        } else {
            games = gameRepository.findAll().list();
        }

        return games.stream().map(game -> gameMapper.toResponse(game)).toList();


    }

    @Transactional
    public void delete (Long id){
        boolean deleted = gameRepository.deleteById(id);
        if (!deleted){
            throw new GameNotFoundException("El juego que usted quiere borrar no existe");
        }
    }


    private void validateDates(LocalDate startDate, LocalDate endDate){
        if (startDate != null && endDate != null && endDate.isBefore(startDate)){
            throw new InvalidGameDataException("Las fechas son invalidas o incorrectas");
        }
    }

}
