package com.cafeteria.CafeteriaAPI.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Esta anotación hará que, si se lanza la excepción, Spring devuelva un error 400 Bad Request
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class TurnoException extends RuntimeException {
    public TurnoException(String message) {
        super(message);
    }
}