package org.example.inventorytransferservice.web.dto;

import org.example.inventorytransferservice.domain.GameCharacter;

import java.time.Instant;

public class CharacterResponse {

    private String id;
    private String name;
    private Instant createdAt;

    public CharacterResponse() {
    }

    public CharacterResponse(String id, String name, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
    }

    public static CharacterResponse from(GameCharacter character) {
        return new CharacterResponse(character.getId(), character.getName(), character.getCreatedAt());
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}