package org.example.inventorytransferservice.exception;

public class ItemNotFoundException extends DomainException {

    public ItemNotFoundException(String itemId) {
        super("Item not found: " + itemId);
    }

    @Override
    public String errorCode() {
        return "ITEM_NOT_FOUND";
    }
}