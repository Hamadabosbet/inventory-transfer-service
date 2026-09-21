package org.example.inventorytransferservice.web.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateCharacterRequest {

    @NotBlank(message = "name must not be blank")
    private String name;

    public CreateCharacterRequest() {
    }

    public CreateCharacterRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}