package com.iit.internship.exception;

/** L'élément demandé n'existe pas. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
