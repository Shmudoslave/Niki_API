package com.niki.common.exception;

public class EntityNotFoundException extends BusinessException {

    public EntityNotFoundException(String message) {
        super(message);
    }

    public EntityNotFoundException(String entity, Long id) {
        super(entity + " not found with id: " + id);
    }

    public EntityNotFoundException(String entity, String field, String value) {
        super(entity + " not found with " + field + ": " + value);
    }
}