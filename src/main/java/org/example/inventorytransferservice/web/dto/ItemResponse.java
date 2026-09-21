package org.example.inventorytransferservice.web.dto;

import org.example.inventorytransferservice.domain.Item;

import java.time.Instant;

public class ItemResponse {

    private String id;
    private String name;
    private String ownerId;
    private Instant createdAt;

    public ItemResponse() {
    }

    public ItemResponse(String id, String name, String ownerId, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
    }

    public static ItemResponse from(Item item) {
        return new ItemResponse(item.getId(), item.getName(), item.getOwnerId(), item.getCreatedAt());
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}