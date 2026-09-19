package org.example.inventorytransferservice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * An immutable audit record of a completed transfer. We only ever persist COMPLETED
 * transfers: a failed attempt (validation error, ownership mismatch, etc.) never
 * touches this table, since there is nothing meaningful to record.
 */
@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "item_id", nullable = false, length = 64)
    private String itemId;

    @Column(name = "from_character_id", nullable = false, length = 64)
    private String fromCharacterId;

    @Column(name = "to_character_id", nullable = false, length = 64)
    private String toCharacterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TransferStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Transfer() {
        // JPA
    }

    public Transfer(String id, String itemId, String fromCharacterId, String toCharacterId, TransferStatus status) {
        this.id = id;
        this.itemId = itemId;
        this.fromCharacterId = fromCharacterId;
        this.toCharacterId = toCharacterId;
        this.status = status;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getItemId() {
        return itemId;
    }

    public String getFromCharacterId() {
        return fromCharacterId;
    }

    public String getToCharacterId() {
        return toCharacterId;
    }

    public TransferStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}