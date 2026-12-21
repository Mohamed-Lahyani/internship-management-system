package com.iit.internship.exception;

/** Une règle métier interdit l'opération demandée. */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
