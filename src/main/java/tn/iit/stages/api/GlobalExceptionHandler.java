package tn.iit.stages.api;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice(basePackages = "tn.iit.stages.api")
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException exception,
                                    HttpServletRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> fields.put(error.getField(), error.getDefaultMessage()));
        exception.getBindingResult().getGlobalErrors()
                .forEach(error -> fields.put(error.getObjectName(), error.getDefaultMessage()));

        ProblemDetail problem = problem(
                HttpStatus.BAD_REQUEST,
                "Requete invalide",
                "Les champs suivants sont invalides : " + fields,
                request
        );
        problem.setProperty("champs", fields);
        return problem;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail constraintViolation(ConstraintViolationException exception,
                                             HttpServletRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation -> {
            String field = violation.getPropertyPath().toString();
            fields.put(field, violation.getMessage());
        });

        ProblemDetail problem = problem(
                HttpStatus.BAD_REQUEST,
                "Parametre invalide",
                "Un ou plusieurs parametres sont invalides.",
                request
        );
        problem.setProperty("champs", fields);
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail invalidJson(HttpMessageNotReadableException exception,
                                     HttpServletRequest request) {
        return problem(
                HttpStatus.BAD_REQUEST,
                "JSON invalide",
                "Le corps JSON est invalide ou contient une valeur incorrecte.",
                request
        );
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ProblemDetail invalidParameter(Exception exception, HttpServletRequest request) {
        return problem(
                HttpStatus.BAD_REQUEST,
                "Parametre invalide",
                "Un parametre obligatoire est manquant ou incorrect.",
                request
        );
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail notFound(NoSuchElementException exception,
                                  HttpServletRequest request) {
        return problem(
                HttpStatus.NOT_FOUND,
                "Ressource inexistante",
                "La ressource demandee est introuvable.",
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail conflict(DataIntegrityViolationException exception,
                                  HttpServletRequest request) {
        return problem(
                HttpStatus.CONFLICT,
                "Conflit de donnees",
                "La ressource est liee a d'autres donnees et ne peut pas etre supprimee.",
                request
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail responseStatus(ResponseStatusException exception,
                                        HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(exception.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        String title = switch (status) {
            case BAD_REQUEST -> "Requete invalide";
            case FORBIDDEN -> "Action interdite";
            case UNAUTHORIZED -> "Connexion refusee";
            case NOT_FOUND -> "Ressource inexistante";
            default -> "Erreur";
        };

        return problem(status, title, exception.getReason(), request);
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail,
                                  HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setInstance(java.net.URI.create(request.getRequestURI()));
        return problem;
    }
}
