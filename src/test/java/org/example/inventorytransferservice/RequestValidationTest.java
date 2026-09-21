package org.example.inventorytransferservice;

import org.example.inventorytransferservice.web.dto.CreateCharacterRequest;
import org.example.inventorytransferservice.web.dto.CreateItemRequest;
import org.example.inventorytransferservice.web.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class RequestValidationTest extends AbstractIntegrationTest {

    private ResponseEntity<ErrorResponse> post(String path, String body, MediaType contentType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(contentType);
        return restTemplate.postForEntity(path, new HttpEntity<>(body, headers), ErrorResponse.class);
    }

    @Test
    void rejectsCharacterWithBlankName() {
        ResponseEntity<ErrorResponse> response = restTemplate.postForEntity(
                "/characters", new CreateCharacterRequest("  "), ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getError()).isEqualTo("VALIDATION_ERROR");
    }

    @Test
    void rejectsItemWithBlankName() {
        String owner = createCharacter("Validator");

        ResponseEntity<ErrorResponse> response = restTemplate.postForEntity(
                "/characters/" + owner + "/items", new CreateItemRequest(""), ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getError()).isEqualTo("VALIDATION_ERROR");
    }

    @Test
    void rejectsTransferWithMissingFields() {
        ResponseEntity<ErrorResponse> response = post("/transfers", "{\"fromCharacterId\": \"a\"}",
                MediaType.APPLICATION_JSON);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getError()).isEqualTo("VALIDATION_ERROR");
    }

    @Test
    void addingAnItemToAnUnknownCharacterIsNotFound() {
        ResponseEntity<ErrorResponse> response = restTemplate.postForEntity(
                "/characters/does-not-exist/items", new CreateItemRequest("Sword"), ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getError()).isEqualTo("CHARACTER_NOT_FOUND");
    }

    @Test
    void listingTheInventoryOfAnUnknownCharacterIsNotFound() {
        ResponseEntity<ErrorResponse> response = restTemplate.getForEntity(
                "/characters/does-not-exist/inventory", ErrorResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getError()).isEqualTo("CHARACTER_NOT_FOUND");
    }

    @Test
    void malformedJsonIsABadRequestNotAServerError() {
        ResponseEntity<ErrorResponse> response = post("/characters", "{name: Alice}", MediaType.APPLICATION_JSON);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getError()).isEqualTo("MALFORMED_REQUEST");
    }

    @Test
    void nonJsonContentTypeIsUnsupportedMediaType() {
        ResponseEntity<ErrorResponse> response = post("/characters", "name=Alice", MediaType.TEXT_PLAIN);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        assertThat(response.getBody().getError()).isEqualTo("UNSUPPORTED_MEDIA_TYPE");
    }
}
