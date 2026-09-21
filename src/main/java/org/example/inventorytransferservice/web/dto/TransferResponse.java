package org.example.inventorytransferservice.web.dto;

import org.example.inventorytransferservice.domain.Transfer;

import java.time.Instant;

public class TransferResponse {

    private String transferId;
    private String itemId;
    private String fromCharacterId;
    private String toCharacterId;
    private String status;
    private Instant timestamp;

    public TransferResponse() {
    }

    public TransferResponse(String transferId, String itemId, String fromCharacterId,
                            String toCharacterId, String status, Instant timestamp) {
        this.transferId = transferId;
        this.itemId = itemId;
        this.fromCharacterId = fromCharacterId;
        this.toCharacterId = toCharacterId;
        this.status = status;
        this.timestamp = timestamp;
    }

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getItemId(),
                transfer.getFromCharacterId(),
                transfer.getToCharacterId(),
                transfer.getStatus().name(),
                transfer.getCreatedAt()
        );
    }

    public String getTransferId() {
        return transferId;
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

    public String getStatus() {
        return status;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}