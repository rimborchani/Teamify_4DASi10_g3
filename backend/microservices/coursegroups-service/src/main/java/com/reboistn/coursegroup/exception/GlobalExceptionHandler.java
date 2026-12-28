package com.reboistn.coursegroup.exception;

import feign.FeignException;
import feign.codec.DecodeException;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail introuvable(NotFoundException e) {
        return probleme(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail conflit(ConflictException e) {
        return probleme(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    public ProblemDetail integrite(Exception e) {
        return probleme(HttpStatus.CONFLICT, "Conflit sur les données, rechargez puis réessayez");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException e) {
        return probleme(HttpStatus.BAD_REQUEST, String.join(" ; ", e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage()).toList()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            IllegalArgumentException.class})
    public ProblemDetail requete(Exception e) {
        return probleme(HttpStatus.BAD_REQUEST, "Requête invalide : vérifiez le format et les valeurs envoyées");
    }

    private ProblemDetail probleme(HttpStatus statut, String detail) {
        return ProblemDetail.forStatusAndDetail(statut, detail);
    }
    @ExceptionHandler(DecodeException.class)
    public ProblemDetail reponseIllisible(DecodeException e) {
        return probleme(HttpStatus.BAD_GATEWAY, "Réponse illisible de Profiling");
    }

    @ExceptionHandler(FeignException.class)
    public ProblemDetail serviceIndisponible(FeignException e) {
        return probleme(HttpStatus.SERVICE_UNAVAILABLE, "Service Profiling indisponible");
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ProblemDetail distantIntrouvable(FeignException.NotFound e) {
        return probleme(HttpStatus.NOT_FOUND, "Ressource introuvable dans Profiling");
    }
}
