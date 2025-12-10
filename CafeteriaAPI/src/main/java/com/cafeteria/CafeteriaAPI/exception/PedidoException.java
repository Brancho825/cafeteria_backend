package com.cafeteria.CafeteriaAPI.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // Devolverá un 400
public class PedidoException extends RuntimeException {
    public PedidoException(String message) {
        super(message);
    }
}