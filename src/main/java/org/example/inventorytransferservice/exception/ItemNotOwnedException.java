package org.example.inventorytransferservice.exception;

public class ItemNotOwnedException extends DomainException {

    public ItemNotOwnedException(String itemId, String characterId) {
        super("Item " + itemId + " is not owned by character " + characterId);
    }

    @Override
    public String errorCode() {
        return "ITEM_NOT_OWNED";
    }
}