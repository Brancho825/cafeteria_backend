package com.cafeteria.CafeteriaAPI.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ProductoException extends RuntimeException {
    public ProductoException(String message) {
        super(message);
    }
}