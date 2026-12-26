package com.iit.internship.controller.rest;

import com.iit.internship.exception.*;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/** Transforme les erreurs en réponses JSON (seulement pour l'API REST). */
@RestControllerAdvice(basePackages = "com.iit.internship.controller.rest")
public class GestionErreursRest {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail introuvable(RessourceIntrouvableException e) {
        return erreur(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(AccesRefuseException.class)
    public ProblemDetail refuse(AccesRefuseException e) {
        return erreur(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    public ProblemDetail regle(RegleMetierException e) {
        return erreur(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    public ProblemDetail conflit(Exception e) {
        return erreur(HttpStatus.CONFLICT, "Donnée en double ou modifiée entre-temps. Rechargez la page.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail invalide(MethodArgumentNotValidException e) {
        return erreur(HttpStatus.BAD_REQUEST, e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .collect(Collectors.joining(", ")));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail invalide(ConstraintViolationException e) {
        return erreur(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    private ProblemDetail erreur(HttpStatus statut, String message) {
        return ProblemDetail.forStatusAndDetail(statut, message);
    }
}
