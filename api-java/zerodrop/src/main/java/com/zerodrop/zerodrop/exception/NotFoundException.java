package com.zerodrop.zerodrop.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String recurso, Object id) {
        super(recurso + " não encontrado: " + id);
    }
}
