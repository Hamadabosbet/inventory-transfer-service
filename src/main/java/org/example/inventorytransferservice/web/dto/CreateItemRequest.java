package org.example.inventorytransferservice.web.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateItemRequest {

    @NotBlank(message = "name must not be blank")
    private String name;

    public CreateItemRequest() {
    }

    public CreateItemRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}