package org.example.inventorytransferservice.exception;

public class IdempotencyConflictException extends DomainException {

    public IdempotencyConflictException(String key) {
        super("Idempotency-Key '" + key + "' was already used with a different request body");
    }

    @Override
    public String errorCode() {
        return "IDEMPOTENCY_KEY_CONFLICT";
    }
}