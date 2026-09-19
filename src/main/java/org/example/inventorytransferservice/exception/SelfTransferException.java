package org.example.inventorytransferservice.exception;

public class SelfTransferException extends DomainException {

    public SelfTransferException(String characterId) {
        super("Cannot transfer an item to the same character: " + characterId);
    }

    @Override
    public String errorCode() {
        return "SELF_TRANSFER_NOT_ALLOWED";
    }
}