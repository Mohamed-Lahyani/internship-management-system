package com.iit.internship.exception;

/** L'utilisateur n'a pas le droit d'agir sur cet élément. */
public class AccesRefuseException extends RuntimeException {

    public AccesRefuseException(String message) {
        super(message);
    }
}
