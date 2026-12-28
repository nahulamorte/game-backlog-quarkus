package backlog.nahuel.backlog.repository;

import backlog.nahuel.backlog.entity.Game;
import backlog.nahuel.backlog.entity.GameStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Parameters;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class GameRepository implements PanacheRepository<Game> {

    public List<Game> findByStatus(GameStatus status){
        return list("status", status);
    }

    public List<Game> searchByTitle(String title){
        return list("lower(title) like lower(?1)", "%" + title + "%");
    }

    public List<Game> searchRatingHigherThan(BigDecimal rating){
        return list("rating >= ?1", rating);
    }

    public List<Game> searchRatingLowerThan(BigDecimal rating){
        return list("rating <= ?1", rating);
    }

    public List<Game> findByStatusAndTitle(GameStatus status, String title){
        return list(
                "status = :status and lower(title) like lower(:title)",
                Parameters.with("status", status).and("title", "%" + title.trim() + "%")
        );
    }

}
