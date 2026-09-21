package org.example.inventorytransferservice.web.dto;

import jakarta.validation.constraints.NotBlank;

public class TransferRequestDto {

    @NotBlank(message = "fromCharacterId must not be blank")
    private String fromCharacterId;

    @NotBlank(message = "toCharacterId must not be blank")
    private String toCharacterId;

    @NotBlank(message = "itemId must not be blank")
    private String itemId;

    public TransferRequestDto() {
    }

    public TransferRequestDto(String fromCharacterId, String toCharacterId, String itemId) {
        this.fromCharacterId = fromCharacterId;
        this.toCharacterId = toCharacterId;
        this.itemId = itemId;
    }

    public String getFromCharacterId() {
        return fromCharacterId;
    }

    public void setFromCharacterId(String fromCharacterId) {
        this.fromCharacterId = fromCharacterId;
    }

    public String getToCharacterId() {
        return toCharacterId;
    }

    public void setToCharacterId(String toCharacterId) {
        this.toCharacterId = toCharacterId;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }
}