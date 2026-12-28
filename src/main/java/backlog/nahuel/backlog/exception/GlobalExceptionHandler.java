package backlog.nahuel.backlog.exception;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.time.LocalDateTime;
import java.util.List;

public class GlobalExceptionHandler {
    @ServerExceptionMapper
    public Response handleNotFound(GameNotFoundException ex){
        ErrorResponse error = new ErrorResponse(
                ex.getMessage(),
                Response.Status.NOT_FOUND.getStatusCode(),
                LocalDateTime.now(),
                List.of()
        );
        return Response.status(Response.Status.NOT_FOUND.getStatusCode()).entity(error).build();
    }

    @ServerExceptionMapper
    public Response handleInvalidData(InvalidGameDataException ex){
        ErrorResponse error = new ErrorResponse(
                ex.getMessage(),
                Response.Status.BAD_REQUEST.getStatusCode(),
                LocalDateTime.now(),
                List.of()
        );
        return Response.status(Response.Status.BAD_REQUEST.getStatusCode()).entity(error).build();
    }


    @ServerExceptionMapper
    public Response handleValidation(ConstraintViolationException ex) {
        List<String> errors = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .toList();
        ErrorResponse error = new ErrorResponse(
                "Error de validación",
                400,
                LocalDateTime.now(),
                errors
        );
        return Response.status(Response.Status.BAD_REQUEST.getStatusCode()).entity(error).build();
    }
}
