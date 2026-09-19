package org.example.inventorytransferservice.exception;

public class CharacterNotFoundException extends DomainException {

    public CharacterNotFoundException(String characterId) {
        super("Character not found: " + characterId);
    }

    @Override
    public String errorCode() {
        return "CHARACTER_NOT_FOUND";
    }
}