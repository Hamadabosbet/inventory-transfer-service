package org.example.inventorytransferservice.exception;

public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }

    /** A short, machine-readable code returned in the error JSON, e.g. "ITEM_NOT_FOUND". */
    public abstract String errorCode();
}